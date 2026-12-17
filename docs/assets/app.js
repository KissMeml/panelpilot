(function () {
  "use strict";

  // Footer year
  var yearEl = document.getElementById("year");
  if (yearEl) yearEl.textContent = String(new Date().getFullYear());

  // Mobile navigation
  var toggle = document.getElementById("navToggle");
  var links = document.getElementById("navLinks");
  if (toggle && links) {
    toggle.addEventListener("click", function () {
      var open = links.classList.toggle("open");
      toggle.setAttribute("aria-expanded", open ? "true" : "false");
      toggle.setAttribute("aria-label", open ? "关闭导航菜单" : "打开导航菜单");
    });
    links.addEventListener("click", function (event) {
      if (event.target.closest("a")) {
        links.classList.remove("open");
        toggle.setAttribute("aria-expanded", "false");
      }
    });
  }

  // Header shadow after scrolling
  var header = document.querySelector(".site-header");
  var onScroll = function () {
    if (header) header.classList.toggle("scrolled", window.scrollY > 6);
  };
  window.addEventListener("scroll", onScroll, { passive: true });
  onScroll();

  // Reveal on scroll
  var revealEls = document.querySelectorAll(".reveal");
  if ("IntersectionObserver" in window && !window.matchMedia("(prefers-reduced-motion: reduce)").matches) {
    var observer = new IntersectionObserver(function (entries) {
      entries.forEach(function (entry) {
        if (entry.isIntersecting) {
          entry.target.classList.add("in");
          observer.unobserve(entry.target);
        }
      });
    }, { threshold: 0.08, rootMargin: "0px 0px -30px 0px" });
    revealEls.forEach(function (el) { observer.observe(el); });
  } else {
    revealEls.forEach(function (el) { el.classList.add("in"); });
  }

  // Latest release metadata from GitHub (progressive enhancement; static fallback stays if offline)
  var RELEASE_API = "https://api.github.com/repos/KissMeml/panelpilot/releases/tags/latest";
  var FALLBACK_VERSION = "1.3.2";

  function plainText(md) {
    return md
      .replace(/`([^`]+)`/g, "$1")
      .replace(/\*\*([^*]+)\*\*/g, "$1")
      .replace(/^\s*[-*]\s+/, "")
      .trim();
  }

  function renderNotes(body) {
    var ul = document.getElementById("releaseNotes");
    if (!ul) return;
    var items = (body || "")
      .split(/\r?\n/)
      .map(function (line) { return line.trim(); })
      .filter(function (line) { return /^[-*]\s+/.test(line); })
      .map(plainText)
      .filter(Boolean)
      .slice(0, 6);
    if (!items.length) return;
    ul.textContent = "";
    items.forEach(function (text) {
      var li = document.createElement("li");
      li.textContent = text;
      ul.appendChild(li);
    });
  }

  fetch(RELEASE_API, { headers: { "Accept": "application/vnd.github+json" } })
    .then(function (res) {
      if (!res.ok) throw new Error("GitHub API " + res.status);
      return res.json();
    })
    .then(function (release) {
      var title = (release.name || "").trim();
      var match = title.match(/(\d+(?:\.\d+)+)/);
      var version = match ? match[1] : FALLBACK_VERSION;

      var badge = document.getElementById("versionBadge");
      if (badge) badge.textContent = "最新版本 v" + version;

      var titleEl = document.getElementById("releaseTitle");
      if (titleEl) titleEl.textContent = "PanelPilot " + version;

      var tagEl = document.getElementById("releaseTag");
      if (tagEl) tagEl.textContent = release.tag_name || "latest";

      var download = document.getElementById("apkDownload");
      if (download && Array.isArray(release.assets)) {
        var apk = release.assets.find(function (asset) {
          return /\.apk$/i.test(asset.name || "");
        });
        if (apk && apk.browser_download_url) download.href = apk.browser_download_url;
      }

      renderNotes(release.body || "");
    })
    .catch(function () {
      // Static fallback content in index.html remains visible.
    });
})();
