# Publish the WolfBoard project page

The responsive site is in `docs/index.html`. The workflow `.github/workflows/publish-page.yml` uploads the `docs/` directory and deploys it to GitHub Pages.

## One-time repository setup

1. Open the WolfBoard repository on GitHub.
2. Open **Settings → Pages**.
3. Under **Build and deployment**, set **Source** to **GitHub Actions**.
4. Merge the page and workflow changes into `main`, or manually run **Publish WolfBoard project page** from the Actions tab.
5. If the workflow reports **deployment skipped**, Pages is still not enabled; complete the one-time setup above and rerun the workflow.
6. Open the successful deployment run. Its environment section contains the exact `page_url`.

The site is not considered published until that deployment succeeds. It labels version `0.5.3-wolf1` as a signed release candidate pending physical-device acceptance; `0.5.2-wolf1` remains the latest published stable APK.
