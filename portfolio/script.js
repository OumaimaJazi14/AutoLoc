const menuButton = document.querySelector(".menu-toggle");
const navigation = document.querySelector("#navigation-principale");

function closeMenu() {
  if (!menuButton || !navigation) {
    return;
  }

  menuButton.setAttribute("aria-expanded", "false");
  menuButton.setAttribute("aria-label", "Ouvrir le menu");
  navigation.classList.remove("is-open");
}

if (menuButton && navigation) {
  menuButton.addEventListener("click", () => {
    const isExpanded = menuButton.getAttribute("aria-expanded") === "true";
    menuButton.setAttribute("aria-expanded", String(!isExpanded));
    menuButton.setAttribute("aria-label", isExpanded ? "Ouvrir le menu" : "Fermer le menu");
    navigation.classList.toggle("is-open", !isExpanded);
  });

  navigation.addEventListener("click", (event) => {
    if (event.target instanceof HTMLAnchorElement) {
      closeMenu();
    }
  });

  document.addEventListener("keydown", (event) => {
    if (event.key === "Escape") {
      closeMenu();
      menuButton.focus();
    }
  });
}

const themeToggle = document.querySelector(".theme-toggle");
if (themeToggle) {
  const themeLabel = themeToggle.querySelector(".theme-toggle-label");
  const themeIcon = themeToggle.querySelector(".theme-toggle-icon");
  const themeColor = document.querySelector('meta[name="theme-color"]');

  themeToggle.addEventListener("click", () => {
    const isLight = document.documentElement.dataset.theme !== "light";
    document.documentElement.dataset.theme = isLight ? "light" : "dark";
    themeToggle.setAttribute("aria-pressed", String(isLight));
    themeToggle.setAttribute(
      "aria-label",
      isLight ? "Activer le thème sombre" : "Activer le thème clair"
    );

    if (themeLabel) {
      themeLabel.textContent = isLight ? "Thème sombre" : "Thème clair";
    }

    if (themeIcon) {
      themeIcon.textContent = isLight ? "☾" : "☼";
    }

    if (themeColor) {
      themeColor.setAttribute("content", isLight ? "#f7f5f6" : "#111214");
    }

    if (navigation && navigation.classList.contains("is-open")) {
      closeMenu();
    }
  });
}

const year = document.querySelector("#current-year");
if (year) {
  year.textContent = String(new Date().getFullYear());
}
