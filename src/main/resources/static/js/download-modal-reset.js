document.addEventListener("DOMContentLoaded", () => {
    document.querySelectorAll("[id^='downloadModal-']").forEach(modalEl => {

        modalEl.addEventListener("hidden.bs.modal", () => {
            const form = modalEl.querySelector("form");
            if (form) form.reset();
        });

    });
});
