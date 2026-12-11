const menuToggle = document.getElementById('menuToggle');
const navMenu = document.getElementById('navMenu');
menuToggle.addEventListener('click', () => {
  const open = navMenu.classList.toggle('open');
  menuToggle.setAttribute('aria-expanded', String(open));
});
navMenu.querySelectorAll('a').forEach(link => link.addEventListener('click', () => {
  navMenu.classList.remove('open');
  menuToggle.setAttribute('aria-expanded', 'false');
}));
document.querySelectorAll('.filter').forEach(button => {
  button.addEventListener('click', () => {
    document.querySelectorAll('.filter').forEach(item => item.classList.remove('active'));
    button.classList.add('active');
    const filter = button.dataset.filter;
    document.querySelectorAll('.flaw-card').forEach(card => {
      card.classList.toggle('hidden', filter !== 'all' && card.dataset.owner !== filter);
    });
  });
});
// Prevent empty placeholder links from jumping to the top of the page.
document.querySelectorAll('a[href="#"]').forEach(link => {
  link.addEventListener('click', event => {
    event.preventDefault();
    alert('Replace this placeholder with the actual video, report or evidence URL.');
  });
});

// DFD IMAGE LIGHTBOX
const dfdImages = document.querySelectorAll('.dfd-image');
const lightbox = document.getElementById('imageLightbox');
const lightboxImage = document.getElementById('lightboxImage');

dfdImages.forEach(image => {
  image.addEventListener('click', () => {
    lightboxImage.src = image.src;
    lightboxImage.alt = image.alt;

    lightbox.classList.add('active');
    document.body.style.overflow = 'hidden';
  });
});

// Close lightbox
function closeLightbox() {
  lightbox.classList.remove('active');
  document.body.style.overflow = '';
}

lightbox.addEventListener('click', event => {
  if (
    event.target === lightbox ||
    event.target.classList.contains('lightbox-close')
  ) {
    closeLightbox();
  }
});

// Close using Escape key
document.addEventListener('keydown', event => {
  if (event.key === 'Escape' && lightbox.classList.contains('active')) {
    closeLightbox();
  }
});
