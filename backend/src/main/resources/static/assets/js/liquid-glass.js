const VERT = `attribute vec2 p; void main(){ gl_Position = vec4(p, 0., 1.); }`;
const FRAG = `
precision highp float;
uniform sampler2D uA, uB;
uniform vec2 uRes, uSizeA, uSizeB, uPos, uHalf, uLight, uShift;
uniform float uRadius, uBezel, uDepth, uIor, uSplit, uFrost, uMix, uTint;

float sdf(vec2 p, float r){
  vec2 q = abs(p) - uHalf + r;
  return min(max(q.x, q.y), 0.) + length(max(q, 0.)) - r;
}
vec2 cover(vec2 px, vec2 size){
  float s = max(uRes.x / size.x, uRes.y / size.y);
  return (px - .5 * uRes) / (size * s) + .5;
}
vec3 scene(vec2 px){
  float edge = uRes.x * (1. - uMix);
  vec3 a = texture2D(uA, cover(px + vec2(uRes.x * uMix * .3, 0.), uSizeA)).rgb;
  vec3 b = texture2D(uB, cover(px - vec2(edge * .3, 0.), uSizeB)).rgb;
  return mix(a, b, smoothstep(edge - 1., edge + 1., px.x) * step(.0001, uMix));
}
vec3 frosted(vec2 px){
  if (uFrost < .5) return scene(px);
  vec3 c = vec3(0.);
  float total = 0.;
  for (int i = 0; i < 28; i++){
    float f = (float(i) + .5) / 28., a = float(i) * 2.39996, w = exp(-2. * f);
    c += scene(px + vec2(cos(a), sin(a)) * sqrt(f) * uFrost * 1.6) * w;
    total += w;
  }
  return c / total;
}
void main(){
  vec2 px = vec2(gl_FragCoord.x, uRes.y - gl_FragCoord.y);
  vec2 p = px - uPos;
  float d = sdf(p, uRadius);
  vec3 bg = scene(px);
  float shadow = exp(-max(sdf(p - vec2(0., uBezel * .15), uRadius), 0.) / (uBezel * .3));
  bg *= 1. - .28 * shadow;
  if (d > 1.){ gl_FragColor = vec4(bg, 1.); return; }

  vec2 e = vec2(1., 0.);
  float lr = max(uRadius, uBezel);
  vec2 g = vec2(sdf(p + e.xy, lr) - sdf(p - e.xy, lr), sdf(p + e.yx, lr) - sdf(p - e.yx, lr));
  g /= max(length(g), .0001);
  float t = clamp(-d / uBezel, 0., 1.);
  float k = 1. - t;
  float h = pow(max(1. - k * k * k, .0001), .3333);
  float slope = min(k * k / (h * h), 6.);
  vec3 n = normalize(vec3(g * slope * uDepth / uBezel, 1.));

  vec3 col;
  for (int i = 0; i < 3; i++){
    float ior = uIor + (float(i) - 1.) * uSplit;
    vec3 r = refract(vec3(0., 0., -1.), n, 1. / ior);
    vec2 off = r.xy / -r.z * uDepth * (.35 + h);
    vec3 s = frosted(px + off + uShift * h);
    if (i == 0) col.r = s.r; else if (i == 1) col.g = s.g; else col.b = s.b;
  }
  col = mix(col, vec3(1.), uTint);
  float facing = dot(g, uLight);
  float rim = exp(d / 1.6) * (.18 + .82 * pow(abs(facing), 3.));
  float sheen = pow(k, 5.) * pow(max(facing, 0.), 2.) * .28;
  col = col * (1. - .16 * pow(k, 3.) * max(-facing, 0.)) + rim * .75 + sheen;
  gl_FragColor = vec4(mix(col, bg, smoothstep(-1., 1., d)), 1.);
}`;

function spring(value, stiffness, damping) {
  return {
    value, target: value, velocity: 0,
    step(dt) {
      this.velocity += ((this.target - this.value) * stiffness - this.velocity * damping) * dt;
      this.value += this.velocity * dt;
    },
    get resting() { return Math.abs(this.velocity) < .02 && Math.abs(this.target - this.value) < .02; },
  };
}

export function createLiquidGlass(canvas, card, options = {}) {
  const o = { radius: 40, bezel: 100, depth: 80, ior: 1.5, split: .035, frost: 0, tint: .03, draggable: true, ...options };
  const gl = canvas.getContext('webgl', { antialias: false, alpha: false });
  if (!gl) return null;
  const still = matchMedia('(prefers-reduced-motion: reduce)');

  const program = gl.createProgram();
  for (const [type, src] of [[gl.VERTEX_SHADER, VERT], [gl.FRAGMENT_SHADER, FRAG]]) {
    const s = gl.createShader(type);
    gl.shaderSource(s, src); gl.compileShader(s);
    if (!gl.getShaderParameter(s, gl.COMPILE_STATUS)) { console.error(gl.getShaderInfoLog(s)); return null; }
    gl.attachShader(program, s);
  }
  gl.linkProgram(program); gl.useProgram(program);
  gl.bindBuffer(gl.ARRAY_BUFFER, gl.createBuffer());
  gl.bufferData(gl.ARRAY_BUFFER, new Float32Array([-1, -1, 3, -1, -1, 3]), gl.STATIC_DRAW);
  const loc = gl.getAttribLocation(program, 'p');
  gl.enableVertexAttribArray(loc); gl.vertexAttribPointer(loc, 2, gl.FLOAT, false, 0, 0);
  const u = (name) => gl.getUniformLocation(program, name);
  const U = Object.fromEntries(['uA', 'uB', 'uRes', 'uSizeA', 'uSizeB', 'uPos', 'uHalf', 'uLight', 'uShift', 'uRadius', 'uBezel', 'uDepth', 'uIor', 'uSplit', 'uFrost', 'uMix', 'uTint'].map((n) => [n, u(n)]));

  const makeLayer = () => {
    const tex = gl.createTexture();
    gl.bindTexture(gl.TEXTURE_2D, tex);
    for (const [k, v] of [[gl.TEXTURE_WRAP_S, gl.CLAMP_TO_EDGE], [gl.TEXTURE_WRAP_T, gl.CLAMP_TO_EDGE], [gl.TEXTURE_MIN_FILTER, gl.LINEAR]]) gl.texParameteri(gl.TEXTURE_2D, k, v);
    gl.texImage2D(gl.TEXTURE_2D, 0, gl.RGB, 1, 1, 0, gl.RGB, gl.UNSIGNED_BYTE, new Uint8Array([20, 20, 24]));
    return { tex, source: null, w: 1, h: 1 };
  };
  const upload = (layer) => {
    const s = layer.source;
    if (!s || (s.tagName === 'VIDEO' && s.readyState < 2)) return;
    gl.bindTexture(gl.TEXTURE_2D, layer.tex);
    gl.texImage2D(gl.TEXTURE_2D, 0, gl.RGB, gl.RGB, gl.UNSIGNED_BYTE, s);
    layer.w = s.videoWidth || s.naturalWidth || s.width;
    layer.h = s.videoHeight || s.naturalHeight || s.height;
  };
  let a = makeLayer(), b = makeLayer();

  const x = spring(0, 170, 15), y = spring(0, 170, 15), press = spring(0, 320, 15), mix = spring(0, 90, 19);
  const light = { x: -.55, y: -.83 };
  let frame = 0, last = 0, visible = true, drag = null, shownX = 0, shownY = 0;

  const live = (layer) => layer.source?.tagName === 'VIDEO' && !layer.source.paused;
  function draw(now) {
    frame = 0;
    const dt = Math.min(Math.max(now - last, 0) / 1000, 1 / 30); last = now;
    const all = [x, y, press, mix];
    if (still.matches) all.forEach((s) => { s.value = s.target; s.velocity = 0; });
    else for (let i = 0; i < 2; i++) all.forEach((s) => s.step(dt / 2));
    if (mix.target === 1 && mix.value > .998) { [a, b] = [b, a]; mix.value = mix.target = mix.velocity = 0; }
    if (live(a)) upload(a);
    if (live(b)) upload(b);

    const dpr = Math.min(devicePixelRatio || 1, 2), r = canvas.getBoundingClientRect(), c = card.getBoundingClientRect();
    const W = Math.round(r.width * dpr), H = Math.round(r.height * dpr);
    if (canvas.width !== W || canvas.height !== H) { canvas.width = W; canvas.height = H; }
    gl.viewport(0, 0, W, H);

    const clamp = (v, m) => Math.max(-m, Math.min(m, v));
    const sx = clamp(Math.abs(x.velocity) / 9000, .14), sy = clamp(Math.abs(y.velocity) / 9000, .14);
    const grow = 1 + press.value * .04;
    const w = card.offsetWidth, h = card.offsetHeight;
    const scaleX = grow * (1 + sx - sy * .6), scaleY = grow * (1 + sy - sx * .6);
    card.style.translate = `${x.value}px ${y.value}px`;
    const left = c.left - r.left - shownX + x.value, top = c.top - r.top - shownY + y.value;
    shownX = x.value; shownY = y.value;

    gl.activeTexture(gl.TEXTURE0); gl.bindTexture(gl.TEXTURE_2D, a.tex); gl.uniform1i(U.uA, 0);
    gl.activeTexture(gl.TEXTURE1); gl.bindTexture(gl.TEXTURE_2D, b.tex); gl.uniform1i(U.uB, 1);
    gl.activeTexture(gl.TEXTURE0);
    gl.uniform2f(U.uRes, W, H);
    gl.uniform2f(U.uSizeA, a.w, a.h); gl.uniform2f(U.uSizeB, b.w, b.h);
    gl.uniform2f(U.uPos, (left + w / 2) * dpr, (top + h / 2) * dpr);
    gl.uniform2f(U.uHalf, w / 2 * scaleX * dpr, h / 2 * scaleY * dpr);
    gl.uniform2f(U.uLight, light.x, light.y);
    gl.uniform2f(U.uShift, clamp(-x.velocity * .012, 18) * dpr, clamp(-y.velocity * .012, 18) * dpr);
    const bezel = Math.min(o.bezel, Math.min(w, h) / 2);
    gl.uniform1f(U.uRadius, Math.min(o.radius, w / 2, h / 2) * dpr);
    gl.uniform1f(U.uBezel, bezel * dpr);
    gl.uniform1f(U.uDepth, o.depth * (bezel / o.bezel) * (1 + press.value * .35) * dpr);
    gl.uniform1f(U.uIor, o.ior); gl.uniform1f(U.uSplit, o.split); gl.uniform1f(U.uFrost, o.frost * dpr);
    gl.uniform1f(U.uMix, Math.max(0, Math.min(1, mix.value))); gl.uniform1f(U.uTint, o.tint);
    gl.drawArrays(gl.TRIANGLES, 0, 3);
    if (mix.target === 1 || ![x, y, press].every((s) => s.resting) || live(a) || live(b)) wake();
  }
  function wake() {
    if (frame || !visible) return;
    if (performance.now() - last > 100) last = performance.now();
    frame = requestAnimationFrame(draw);
  }

  const off = new AbortController(), on = { signal: off.signal };
  addEventListener('resize', wake, on);
  still.addEventListener('change', wake, on);
  canvas.parentElement.addEventListener('pointermove', (e) => {
    const c = card.getBoundingClientRect(), dx = e.clientX - c.left - c.width / 2, dy = e.clientY - c.top - c.height / 2, len = Math.hypot(dx, dy);
    if (len > 1 && !still.matches) { light.x = dx / len; light.y = dy / len; wake(); }
  }, on);
  if (o.draggable) {
    card.style.touchAction = 'none';
    card.addEventListener('pointerdown', (e) => {
      if (e.target.closest('a, button, input, select, textarea')) return;
      drag = { px: e.clientX - x.target, py: e.clientY - y.target };
      card.setPointerCapture(e.pointerId); press.target = 1; wake();
    }, on);
    card.addEventListener('pointermove', (e) => {
      if (!drag) return;
      const r = canvas.getBoundingClientRect(), c = card.getBoundingClientRect();
      const homeX = c.left - r.left - shownX, homeY = c.top - r.top - shownY;
      x.target = Math.max(-homeX, Math.min(r.width - c.width - homeX, e.clientX - drag.px));
      y.target = Math.max(-homeY, Math.min(r.height - c.height - homeY, e.clientY - drag.py));
      wake();
    }, on);
    for (const type of ['pointerup', 'pointercancel']) card.addEventListener(type, () => { drag = null; press.target = 0; if (o.snapBack) x.target = y.target = 0; wake(); }, on);
  }
  const seen = new IntersectionObserver(([entry]) => { visible = entry.isIntersecting; if (visible) wake(); });
  seen.observe(canvas);
  const sized = new ResizeObserver(wake); sized.observe(card); sized.observe(canvas);

  return {
    setBackdrop(source, { slide = true } = {}) {
      if (!a.source || !slide || still.matches) { a.source = source; upload(a); mix.value = mix.target = mix.velocity = 0; }
      else {
        if (mix.target === 1) { [a, b] = [b, a]; mix.value = mix.velocity = 0; }
        b.source = source; upload(b); mix.target = 1;
      }
      wake();
    },
    moveTo(nx, ny) { x.target = nx; y.target = ny; wake(); },
    set(next) { Object.assign(o, next); wake(); },
    destroy() { off.abort(); seen.disconnect(); sized.disconnect(); cancelAnimationFrame(frame); gl.getExtension('WEBGL_lose_context')?.loseContext(); },
  };
}
