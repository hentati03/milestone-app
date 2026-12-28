let glassId = 0;
export function applyDomGlass(el, options = {}) {
  const o = { radius: 28, bezel: 30, depth: 34, ior: 1.5, split: .1, frost: 1, ...options };
  const chromium = navigator.userAgentData?.brands.some((b) => b.brand === 'Chromium');
  if (!chromium) return () => {};
  const id = `glass-${++glassId}`, NS = 'http://www.w3.org/2000/svg';
  const svg = document.createElementNS(NS, 'svg');
  svg.setAttribute('aria-hidden', 'true');
  svg.style.cssText = 'position:absolute;width:0;height:0';
  document.body.append(svg);

  const build = () => {
    const w = Math.round(el.offsetWidth), h = Math.round(el.offsetHeight);
    if (!w || !h) return;
    const bezel = Math.min(o.bezel, w / 2, h / 2), radius = Math.min(o.radius, w / 2, h / 2), lens = Math.max(radius, bezel);
    const field = (x, y, r) => {
      const qx = Math.abs(x) - w / 2 + r, qy = Math.abs(y) - h / 2 + r;
      return Math.min(Math.max(qx, qy), 0) + Math.hypot(Math.max(qx, 0), Math.max(qy, 0)) - r;
    };
    const offsets = new Float32Array(w * h * 2);
    let max = .001;
    for (let j = 0, i = 0; j < h; j++) for (let k = 0; k < w; k++, i += 2) {
      const x = k + .5 - w / 2, y = j + .5 - h / 2, d = field(x, y, radius);
      if (d > 0 || d < -bezel) continue;
      let gx = field(x + 1, y, lens) - field(x - 1, y, lens), gy = field(x, y + 1, lens) - field(x, y - 1, lens);
      const len = Math.hypot(gx, gy) || 1, t = 1 + d / bezel;
      const height = Math.cbrt(Math.max(1 - t ** 3, .0001)), slope = Math.min(t * t / height ** 2, 6) * o.depth / bezel;
      const angle = Math.atan(slope), bend = Math.tan(angle - Math.asin(Math.sin(angle) / o.ior)) * o.depth * (.35 + height);
      offsets[i] = -gx / len * bend; offsets[i + 1] = -gy / len * bend;
      max = Math.max(max, Math.abs(offsets[i]), Math.abs(offsets[i + 1]));
    }
    const c = document.createElement('canvas'); c.width = w; c.height = h;
    const ctx = c.getContext('2d'), img = ctx.createImageData(w, h);
    for (let i = 0; i < w * h; i++) {
      img.data[i * 4] = 127.5 + offsets[i * 2] / max * 127.5;
      img.data[i * 4 + 1] = 127.5 + offsets[i * 2 + 1] / max * 127.5;
      img.data[i * 4 + 3] = 255;
    }
    ctx.putImageData(img, 0, 0);
    const channel = (name, i, row) => `
      <feDisplacementMap in="SourceGraphic" in2="map" scale="${max * 2 * (1 + (i - 1) * o.split)}" xChannelSelector="R" yChannelSelector="G"/>
      <feColorMatrix values="${row}" result="${name}"/>`;
    svg.innerHTML = `<filter id="${id}" filterUnits="userSpaceOnUse" x="0" y="0" width="${w}" height="${h}" color-interpolation-filters="sRGB">
      <feImage href="${c.toDataURL()}" x="0" y="0" width="${w}" height="${h}" preserveAspectRatio="none" result="map"/>
      ${channel('r', 0, '1 0 0 0 0  0 0 0 0 0  0 0 0 0 0  0 0 0 1 0')}
      ${channel('g', 1, '0 0 0 0 0  0 1 0 0 0  0 0 0 0 0  0 0 0 1 0')}
      ${channel('b', 2, '0 0 0 0 0  0 0 0 0 0  0 0 1 0 0  0 0 0 1 0')}
      <feBlend in="r" in2="g" mode="screen" result="rg"/><feBlend in="rg" in2="b" mode="screen"/></filter>`;
    el.style.backdropFilter = `blur(${o.frost}px) url(#${id})`;
  };
  build();
  const sized = new ResizeObserver(build);
  sized.observe(el);
  return () => { sized.disconnect(); svg.remove(); el.style.backdropFilter = ''; };
}
