project = "tap4j"
copyright = "2010–2026, TupiLabs"
author = "TupiLabs"

html_baseurl = "https://tupilabs.com/tap4j/"

extensions = [
    "myst_parser",
]

templates_path = ["_templates"]
exclude_patterns = ["_build", "venv", "Thumbs.db", ".DS_Store"]

html_theme = "pydata_sphinx_theme"

html_title = "tap4j"
html_static_path = ["_static"]
html_css_files = ["custom.css"]

html_theme_options = {
    "logo": {
        "image_light": "_static/logos/tupilabs-mascot.png",
        "image_dark": "_static/logos/tupilabs-mascot.png",
        "text": "tap4j",
    },

    "github_url": "https://github.com/tupilabs/tap4j",
    "show_toc_level": 2,
    "navigation_depth": 3,
    "collapse_navigation": False,

    "footer_start": ["tupilabs-footer"],
    "footer_center": [],
    "footer_end": ["sphinx-version", "theme-version"],
}
