const fileInput = document.getElementById('fileInput');
const fileLabel = document.getElementById('fileLabel');
if (fileInput && fileLabel) {
  fileInput.addEventListener('change', () => {
    fileLabel.textContent = fileInput.files.length ? fileInput.files[0].name : 'Choose a document';
  });
}
const form = document.getElementById('uploadForm');
if (form) {
  form.addEventListener('submit', (event) => {
    if (!fileInput.files.length) {
      event.preventDefault();
      alert('Please choose a PDF or TXT document.');
    }
  });
}
