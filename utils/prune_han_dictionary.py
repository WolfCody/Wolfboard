#!/usr/bin/env python3
"""Build a compact SQLite database containing only the Simplified Chinese Zhengma table."""

from __future__ import annotations

import argparse
import shutil
import sqlite3
import sys
from pathlib import Path


REQUIRED_COLUMNS = {"code", "text", "weight"}


def quote_identifier(value: str) -> str:
    return '"' + value.replace('"', '""') + '"'


def inspect_tables(database: sqlite3.Connection) -> dict[str, set[str]]:
    result: dict[str, set[str]] = {}
    rows = database.execute(
        "SELECT name FROM sqlite_master WHERE type = 'table' AND name NOT LIKE 'sqlite_%'"
    ).fetchall()
    for (name,) in rows:
        columns = {
            row[1]
            for row in database.execute(f"PRAGMA table_info({quote_identifier(name)})")
        }
        result[name] = columns
    return result


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("source", type=Path, help="full source han.sqlite3")
    parser.add_argument("output", type=Path, help="generated compact database path")
    parser.add_argument("table", help="the only table to keep (zhengma)")
    args = parser.parse_args()

    source = args.source.resolve()
    output = args.output.resolve()
    if not source.is_file():
        parser.error(f"source database does not exist: {source}")
    if source == output:
        parser.error("output must not overwrite the archived source database")

    with sqlite3.connect(f"file:{source.as_posix()}?mode=ro", uri=True) as db:
        source_tables = inspect_tables(db)

    if args.table not in source_tables:
        available = ", ".join(sorted(source_tables))
        raise SystemExit(
            f"Required Zhengma table {args.table!r} was not found. "
            f"Available tables: {available}"
        )
    missing_columns = REQUIRED_COLUMNS - source_tables[args.table]
    if missing_columns:
        raise SystemExit(
            f"Table {args.table!r} is missing required columns: "
            f"{', '.join(sorted(missing_columns))}"
        )

    output.parent.mkdir(parents=True, exist_ok=True)
    shutil.copyfile(source, output)

    with sqlite3.connect(output) as db:
        db.execute("PRAGMA foreign_keys = OFF")
        db.execute("PRAGMA journal_mode = DELETE")
        original_tables = inspect_tables(db)
        for table_name in sorted(original_tables):
            if table_name != args.table:
                db.execute(f"DROP TABLE {quote_identifier(table_name)}")

        # Views and triggers are not used by the Han provider. Remove any that
        # may reference the discarded input-method tables.
        for object_type in ("view", "trigger"):
            objects = db.execute(
                "SELECT name FROM sqlite_master WHERE type = ? AND name NOT LIKE 'sqlite_%'",
                (object_type,),
            ).fetchall()
            for (name,) in objects:
                db.execute(f"DROP {object_type.upper()} {quote_identifier(name)}")

        # Prefix suggestions query the table by code and order by code/weight.
        # This composite index avoids a full-table scan and a temporary sort on
        # every keystroke in the Zhengma input method.
        index_name = "idx_zhengma_code_weight"
        db.execute(
            f"CREATE INDEX IF NOT EXISTS {quote_identifier(index_name)} "
            f"ON {quote_identifier(args.table)} (code ASC, weight DESC)"
        )

        db.commit()
        db.execute("VACUUM")

        integrity = db.execute("PRAGMA integrity_check").fetchone()[0]
        if integrity != "ok":
            raise SystemExit(f"SQLite integrity check failed: {integrity}")

        final_tables = inspect_tables(db)
        if set(final_tables) != {args.table}:
            raise SystemExit(
                "Pruned database contains unexpected tables: "
                + ", ".join(sorted(final_tables))
            )
        row_count = db.execute(
            f"SELECT COUNT(*) FROM {quote_identifier(args.table)}"
        ).fetchone()[0]
        if row_count <= 0:
            raise SystemExit("The retained Zhengma table is empty")

        # Fail the build rather than silently packaging a database which would
        # make the Han provider fall back to a full table scan.
        query_plan = db.execute(
            f"EXPLAIN QUERY PLAN "
            f"SELECT code, text FROM {quote_identifier(args.table)} "
            "WHERE code >= ? AND code < ? "
            "ORDER BY code ASC, weight DESC LIMIT ?",
            ("a", "b", 8),
        ).fetchall()
        plan_details = " ".join(str(row[3]) for row in query_plan)
        if "SEARCH" not in plan_details.upper() or index_name not in plan_details:
            raise SystemExit(
                "Zhengma prefix query is not using the expected index: "
                + plan_details
            )

        page_count = db.execute("PRAGMA page_count").fetchone()[0]
        page_size = db.execute("PRAGMA page_size").fetchone()[0]

    print(
        "Pruned Han database: "
        f"{source.stat().st_size:,} -> {output.stat().st_size:,} bytes; "
        f"kept table={args.table}, rows={row_count:,}, "
        f"pages={page_count:,} x {page_size:,}; integrity=ok"
    )
    return 0


if __name__ == "__main__":
    try:
        raise SystemExit(main())
    except sqlite3.Error as error:
        print(f"SQLite pruning failed: {error}", file=sys.stderr)
        raise SystemExit(1)
