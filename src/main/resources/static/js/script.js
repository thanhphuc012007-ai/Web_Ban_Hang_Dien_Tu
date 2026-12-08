/**
 * Electronic Store - Client UI Helpers
 * Luu y: Moi validation nghiep vu duoc kiem tra chat che phia Backend (Spring Boot).
 */
document.addEventListener("DOMContentLoaded", () => {
    initMobileMenu();
    initPasswordToggles();
    initDismissibleAlerts();
});

function initMobileMenu() {
    const toggleBtn = document.getElementById("mobileMenuBtn");
    const navGroup = document.getElementById("navLinksGroup");
    if (!toggleBtn || !navGroup) {
        return;
    }

    toggleBtn.addEventListener("click", () => {
        const isOpen = navGroup.classList.toggle("open");
        toggleBtn.setAttribute("aria-expanded", String(isOpen));
    });
}

function initPasswordToggles() {
    const toggleButtons = document.querySelectorAll("[data-toggle-password]");
    toggleButtons.forEach((button) => {
        button.addEventListener("click", () => {
            const targetId = button.getAttribute("data-toggle-password");
            const input = document.getElementById(targetId);
            if (!input) {
                return;
            }
            const showing = input.type === "text";
            input.type = showing ? "password" : "text";
            button.setAttribute("aria-pressed", String(!showing));
        });
    });
}

function initDismissibleAlerts() {
    const closeButtons = document.querySelectorAll("[data-close-alert]");
    closeButtons.forEach((button) => {
        button.addEventListener("click", () => {
            const alertBox = button.closest(".alert");
            if (alertBox) {
                alertBox.remove();
            }
        });
    });
}
