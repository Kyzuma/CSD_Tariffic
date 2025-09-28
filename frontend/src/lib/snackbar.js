// src/lib/snackbar.js
export function showMessage(type, message) {
  const x = document.getElementById("snackbar");
  if (!x) return;

  // clear previous classes so they don’t stack
  x.className = "";

  // set content and style
  x.textContent = message;
  x.classList.add("show");

  switch (type) {
    case "success":
      x.classList.add("text-bg-success");
      break;
    case "danger":
      x.classList.add("text-bg-danger");
      break;
    case "info":
      x.classList.add("text-bg-info");
      break;
    case "warning":
      x.classList.add("text-bg-warning");
      break;
    default:
      x.classList.add("text-bg-primary");
  }

  // auto-hide after 3s
  setTimeout(() => {
    x.className = x.className.replace("show", "");
  }, 3000);
}
