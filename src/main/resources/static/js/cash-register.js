document.addEventListener("DOMContentLoaded", () => {
    const forms = document.querySelectorAll(".cash-form, .pending-payment-form");

    forms.forEach((form) => {
        const paymentSelect = form.querySelector(".payment-method-select");
        const amountInput = form.querySelector(".amount-received-input");
        const amountLabel = form.querySelector(".amount-received-label");
        const changeLabel = form.querySelector(".change-due-label");
        const totalContainer = form.closest(".panel, .pending-ticket-card")?.querySelector("[data-total]");

        if (!paymentSelect || !amountInput || !amountLabel || !changeLabel || !totalContainer) {
            return;
        }

        const updatePreview = () => {
            const total = Number(totalContainer.dataset.total || "0");
            const received = Number(amountInput.value || "0");
            const paymentMethod = paymentSelect.value;

            if (paymentMethod !== "EFECTIVO") {
                amountInput.value = total.toFixed(2);
                amountInput.readOnly = true;
                amountLabel.textContent = total.toFixed(2);
                changeLabel.textContent = "0.00";
                return;
            }

            amountInput.readOnly = false;
            amountLabel.textContent = received.toFixed(2);
            changeLabel.textContent = Math.max(received - total, 0).toFixed(2);
        };

        paymentSelect.addEventListener("change", updatePreview);
        amountInput.addEventListener("input", updatePreview);
        updatePreview();
    });
});
