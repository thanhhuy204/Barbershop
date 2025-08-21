// Slider đơn giản, dùng lại cho nhiều khu
class Slider {
  constructor(root) {
    this.root = root;
    this.track = root.querySelector('.slider-track');
    this.viewport = root.querySelector('.slider-viewport');
    this.prevBtn = root.querySelector('.prev');
    this.nextBtn = root.querySelector('.next');
    this.slides = Array.from(this.track.children);

    this.autoplay = root.dataset.autoplay === 'true';
    this.interval = Number(root.dataset.interval || 5000);

    // Số card/slide hiển thị đồng thời (style-slider muốn 4 trên desktop)
    this.basePerView = Number(root.dataset.slidesPerView || 1);

    this.index = 0;
    this.resize = this.resize.bind(this);
    this.next = this.next.bind(this);
    this.prev = this.prev.bind(this);

    this.prevBtn.addEventListener('click', this.prev);
    this.nextBtn.addEventListener('click', this.next);
    window.addEventListener('resize', this.resize);

    this.resize();         // set width ngay từ đầu
    if (this.autoplay) this.start();
  }

  calcPerView() {
    const w = this.viewport.clientWidth;
    if (this.basePerView === 1) return 1; // intro-slider
    // style-slider: 4 desktop, 2 tablet, 1 mobile
    if (w < 640) return 1;
    if (w < 1024) return 2;
    return 4;
  }

  resize() {
    this.perView = this.calcPerView();
    this.slideW = this.viewport.clientWidth / this.perView;

    this.slides.forEach(el => {
      el.style.minWidth = `${this.slideW}px`;
      el.style.flex = `0 0 ${this.slideW}px`;
    });

    // Clamp index nếu overflow sau khi đổi kích thước
    const maxIndex = Math.max(0, this.slides.length - this.perView);
    if (this.index > maxIndex) this.index = maxIndex;
    this.update();
  }

  update() {
    const x = -(this.index * this.slideW);
    this.track.style.transform = `translate3d(${x}px,0,0)`;
  }

  next() {
    const maxIndex = Math.max(0, this.slides.length - this.perView);
    this.index = (this.index >= maxIndex) ? 0 : this.index + 1;
    this.update();
    this.restart();
  }

  prev() {
    const maxIndex = Math.max(0, this.slides.length - this.perView);
    this.index = (this.index <= 0) ? maxIndex : this.index - 1;
    this.update();
    this.restart();
  }

  start() {
    this.timer = setInterval(this.next, this.interval);
  }
  stop() { clearInterval(this.timer); }
  restart() { if (this.autoplay) { this.stop(); this.start(); } }
}

// Khởi tạo 2 slider
document.addEventListener('DOMContentLoaded', () => {
  const intro = document.getElementById('intro-slider');
  const style = document.getElementById('style-slider');
  if (intro) new Slider(intro);
  if (style) new Slider(style);
});
