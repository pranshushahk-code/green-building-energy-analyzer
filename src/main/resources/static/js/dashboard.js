document.addEventListener("click", (event) => {
    const addButton = event.target.closest(".add-row");
    if (addButton) {
        const target = document.getElementById(addButton.dataset.target);
        const template = document.getElementById(`${addButton.dataset.kind}-row-template`);
        if (!target || !template) {
            return;
        }

        const index = target.querySelectorAll(".dynamic-row").length;
        target.insertAdjacentHTML("beforeend", template.innerHTML.replaceAll("__index__", String(index)));
        return;
    }

    const removeButton = event.target.closest(".remove-row");
    if (removeButton) {
        const target = document.getElementById(removeButton.dataset.target);
        const row = removeButton.closest(".dynamic-row");
        if (!target || !row) {
            return;
        }

        if (target.querySelectorAll(".dynamic-row").length > 1) {
            row.remove();
            reindexRows(target);
        }
    }
});

function reindexRows(container) {
    container.querySelectorAll(".dynamic-row").forEach((row, index) => {
        row.querySelectorAll("input").forEach((input) => {
            input.name = input.name.replace(/\[\d+]/, `[${index}]`);
        });
    });
}
