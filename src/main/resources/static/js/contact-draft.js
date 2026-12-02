document.querySelector('#contact-form').addEventListener('submit', event => {
    event.preventDefault();
    const form = event.currentTarget;
    const fields = [...form.querySelectorAll('input:checked')].map(box => box.labels[0].innerText.trim());
    const draft = [form.elements.name.value, form.elements.email.value, fields.join(', '), form.elements.message.value].join('\n');
    const link = document.createElement('a');
    link.href = URL.createObjectURL(new Blob([draft], {type: 'text/plain;charset=utf-8'}));
    link.download = '프로젝트-문의.txt';
    link.click();
    setTimeout(() => URL.revokeObjectURL(link.href), 1000);
});
