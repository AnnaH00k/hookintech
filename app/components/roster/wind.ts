const CELLS = 56;
const STEP = 1 / 60;
const MAX_STEPS = 3;

/** How the air behaves. Speeds are CSS pixels per 1/60 second. */
const GUST = 0.85;
const MAX_SPEED = 26;
const SPREADING = 0.15;
const FADING = 0.82;
const CALM = 0.02;
/** Share of a gust that blows outwards from the pointer instead of along its path. */
const OUTWARDS = 0.35;
/** Distance between two injected gusts on a fast swipe, as a share of the gust's radius. */
const SWIPE_SPACING = 0.5;

/** How points move in it: the air pushes, friction slows, walls send them home. */
const PUSH = 0.2;
const FRICTION = 0.965;
const TURBULENCE = 0.2;
/** Once the air around a point was still for this many seconds, the point floats home. */
const REST_SECONDS = 1.2;
const EASE_IN_SECONDS = 0.9;
const HOMEWARD = 0.007;
const HOMEWARD_FRICTION = 0.86;
const STILL_AIR = 0.3;

const clamp = (value: number, low: number, high: number) => Math.min(high, Math.max(low, value));

/**
 * Air that the pointer stirs. A gust also moves the air around it, travels on and fades, and all
 * points drift in it together. Coordinates are CSS pixels with the origin in the middle.
 */
export class Wind {
  private x = new Float32Array(CELLS * CELLS);
  private y = new Float32Array(CELLS * CELLS);
  private nextX = new Float32Array(CELLS * CELLS);
  private nextY = new Float32Array(CELLS * CELLS);
  private readonly velocities: Float32Array;
  private readonly weights: Float32Array;
  /** Seconds since a point was last pushed. */
  private readonly rested: Float32Array;
  private pointer: { x: number; y: number } | null = null;
  private width = 1;
  private height = 1;
  private side = 1;
  private gustRadius = 1;
  private leftover = 0;
  private time = 0;
  private isCalm = true;

  /** `offsets` holds x, y, z per point: how far it was blown from home. Updated in place. */
  constructor(private readonly offsets: Float32Array) {
    this.velocities = new Float32Array(offsets.length);
    this.rested = new Float32Array(offsets.length / 3);
    this.weights = Float32Array.from({ length: offsets.length / 3 }, () => 0.75 + Math.random() / 2);
  }

  /** The size of the room the points can fly in. */
  resize(width: number, height: number, gustRadius: number) {
    this.width = width;
    this.height = height;
    this.side = Math.max(width, height);
    this.gustRadius = gustRadius;
  }

  /** Stops the wind and puts every point back home. */
  reset() {
    for (const field of [this.x, this.y, this.velocities, this.offsets]) field.fill(0);
    this.isCalm = true;
    this.pointer = null;
  }

  pointerMoved(x: number, y: number) {
    const from = this.pointer;
    this.pointer = { x, y };
    if (!from) return;

    const dx = x - from.x;
    const dy = y - from.y;
    const distance = Math.hypot(dx, dy);
    if (distance === 0) return;

    const gusts = Math.ceil(distance / (this.gustRadius * SWIPE_SPACING));
    for (let i = 1; i <= gusts; i++) {
      this.blow(from.x + (dx * i) / gusts, from.y + (dy * i) / gusts, dx * GUST, dy * GUST);
    }
  }

  pointerLeft() {
    this.pointer = null;
  }

  advance(seconds: number, homeX: Float32Array, homeY: Float32Array) {
    this.leftover = Math.min(this.leftover + seconds, STEP * MAX_STEPS);
    for (; this.leftover >= STEP; this.leftover -= STEP) {
      this.time += STEP;
      if (!this.isCalm) this.moveAir();
      this.movePoints(homeX, homeY);
    }
  }

  private toCell(position: number) {
    return (position / this.side + 0.5) * CELLS - 0.5;
  }

  private blow(x: number, y: number, speedX: number, speedY: number) {
    const centerX = this.toCell(x);
    const centerY = this.toCell(y);
    const radius = (this.gustRadius / this.side) * CELLS;
    const speed = Math.hypot(speedX, speedY);
    const limit = Math.min(1, MAX_SPEED / speed);
    const reach = radius * 2.5;

    const firstRow = Math.max(1, Math.floor(centerY - reach));
    const lastRow = Math.min(CELLS - 2, Math.ceil(centerY + reach));
    const firstColumn = Math.max(1, Math.floor(centerX - reach));
    const lastColumn = Math.min(CELLS - 2, Math.ceil(centerX + reach));
    for (let row = firstRow; row <= lastRow; row++) {
      for (let column = firstColumn; column <= lastColumn; column++) {
        const squared = (column - centerX) ** 2 + (row - centerY) ** 2;
        const strength = Math.exp(-squared / (2 * radius * radius)) * 0.5;
        const cell = row * CELLS + column;
        const outwards = (OUTWARDS * speed) / (Math.sqrt(squared) + 0.5);
        const gustX = speedX + (column - centerX) * outwards;
        const gustY = speedY + (row - centerY) * outwards;
        this.x[cell] += (gustX * limit - this.x[cell]) * strength;
        this.y[cell] += (gustY * limit - this.y[cell]) * strength;
      }
    }
    this.isCalm = false;
  }

  private sample(field: Float32Array, column: number, row: number) {
    const c = clamp(column, 0, CELLS - 1.001);
    const r = clamp(row, 0, CELLS - 1.001);
    const left = Math.floor(c);
    const top = Math.floor(r);
    const u = c - left;
    const v = r - top;
    const i = top * CELLS + left;
    return (
      (field[i] * (1 - u) + field[i + 1] * u) * (1 - v) +
      (field[i + CELLS] * (1 - u) + field[i + CELLS + 1] * u) * v
    );
  }

  /** The air carries itself along, drags its neighbours with it and slowly comes to rest. */
  private moveAir() {
    const { x, y, nextX, nextY } = this;
    const cellsPerPixel = CELLS / this.side;
    let fastest = 0;
    for (let row = 1; row < CELLS - 1; row++) {
      for (let column = 1; column < CELLS - 1; column++) {
        const i = row * CELLS + column;
        const fromColumn = column - x[i] * cellsPerPixel;
        const fromRow = row - y[i] * cellsPerPixel;
        const aroundX = (x[i - 1] + x[i + 1] + x[i - CELLS] + x[i + CELLS]) / 4;
        const aroundY = (y[i - 1] + y[i + 1] + y[i - CELLS] + y[i + CELLS]) / 4;
        const carriedX = this.sample(x, fromColumn, fromRow);
        const carriedY = this.sample(y, fromColumn, fromRow);
        nextX[i] = (carriedX + (aroundX - carriedX) * SPREADING) * FADING;
        nextY[i] = (carriedY + (aroundY - carriedY) * SPREADING) * FADING;
        fastest = Math.max(fastest, Math.abs(nextX[i]), Math.abs(nextY[i]));
      }
    }
    [this.x, this.nextX] = [nextX, x];
    [this.y, this.nextY] = [nextY, y];
    if (fastest < CALM) {
      this.x.fill(0);
      this.y.fill(0);
      this.isCalm = true;
    }
  }

  private movePoints(homeX: Float32Array, homeY: Float32Array) {
    const { offsets, velocities, weights, rested, time, isCalm } = this;
    for (let index = 0; index < weights.length; index++) {
      const i = index * 3;
      const j = i + 1;
      let airX = 0;
      let airY = 0;
      if (!isCalm) {
        const x = homeX[index] + offsets[i];
        const y = homeY[index] + offsets[j];
        const column = this.toCell(x);
        const row = this.toCell(y);
        airX = this.sample(this.x, column, row);
        airY = this.sample(this.y, column, row);
        // Eddies: wavy side winds, the stronger the faster the air.
        const eddy = Math.sin(x * 0.021 + time * 2.3) * Math.cos(y * 0.027 - time * 1.9) * TURBULENCE;
        const straightX = airX;
        airX -= airY * eddy;
        airY += straightX * eddy;
      }
      const push = PUSH * weights[index];
      const isPushed = Math.abs(airX) + Math.abs(airY) > STILL_AIR;
      rested[index] = isPushed ? 0 : rested[index] + STEP;
      // Points leave at slightly different times, so the portrait gathers softly.
      const homeward = clamp(
        (rested[index] - REST_SECONDS * weights[index]) / EASE_IN_SECONDS,
        0,
        1
      );
      const friction = FRICTION + (HOMEWARD_FRICTION - FRICTION) * homeward;
      velocities[i] = (velocities[i] + airX * push) * friction - offsets[i] * HOMEWARD * homeward;
      velocities[j] = (velocities[j] + airY * push) * friction - offsets[j] * HOMEWARD * homeward;
      const hitSide = this.moveWithinWall(i, homeX[index], this.width / 2);
      const hitTopOrBottom = this.moveWithinWall(j, homeY[index], this.height / 2);
      if (hitSide || hitTopOrBottom) this.sendHome(index);
    }
  }

  /** Moves a point along one axis. Tells whether it ran into the wall. */
  private moveWithinWall(i: number, home: number, wall: number): boolean {
    const { offsets, velocities } = this;
    offsets[i] += velocities[i];
    const position = home + offsets[i];
    const isOutwards = velocities[i] * position > 0;
    if (Math.abs(position) <= wall || !isOutwards) return false;
    offsets[i] = Math.sign(position) * wall - home;
    return true;
  }

  /** Skips the rest, so the point heads home right away. */
  private sendHome(index: number) {
    this.velocities[index * 3] = 0;
    this.velocities[index * 3 + 1] = 0;
    this.rested[index] = REST_SECONDS * this.weights[index] + EASE_IN_SECONDS;
  }
}
