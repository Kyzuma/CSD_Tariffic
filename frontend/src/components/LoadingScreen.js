export class LoadingScreen {
  constructor() {
    this.createOverlay();
    this.progress = 0;
    this.vanPosition = 50;
    this.parcelCount = 0;
    this.isDragging = false;
    this.parcelElements = [];
    this.isActive = false;
    this.init();
  }

  createOverlay() {
    // Create overlay element if it doesn't exist
    if (document.getElementById("loading-overlay")) return;

    const overlay = document.createElement("div");
    overlay.id = "loading-overlay";
    overlay.className = "hidden";
    overlay.innerHTML = `
      <div class="loading-container">
        <div class="progress-section">
          <div class="progress-label">Loading... <span id="progress-text">0%</span></div>
          <div class="progress-bar-bg">
            <div class="progress-bar-fill" id="progress-bar">0%</div>
          </div>
        </div>
        <div class="game-section" id="game-area">
          <div class="instructions">Use ← → arrows or drag</div>
          <div class="parcel-counter">📦 <span id="parcel-collected">0</span></div>
          <div class="van" id="van">🚐</div>
        </div>
      </div>
    `;
    document.body.appendChild(overlay);

    // Add styles
    if (!document.getElementById("loading-screen-styles")) {
      const style = document.createElement("style");
      style.id = "loading-screen-styles";
      style.textContent = `
        #loading-overlay {
          position: fixed;
          top: 0;
          left: 0;
          width: 100%;
          height: 100%;
          background: rgba(0, 0, 0, 0.85);
          display: flex;
          align-items: center;
          justify-content: center;
          z-index: 9999;
          transition: opacity 0.5s;
        }
        #loading-overlay.hidden {
          opacity: 0;
          pointer-events: none;
        }
        .loading-container {
          background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
          border-radius: 20px;
          padding: 40px;
          width: 90%;
          max-width: 600px;
          box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
        }
        .progress-section {
          margin-bottom: 40px;
        }
        .progress-label {
          color: white;
          font-size: 18px;
          font-weight: 600;
          margin-bottom: 12px;
          font-family: system-ui, -apple-system, sans-serif;
        }
        .progress-bar-bg {
          background: rgba(255, 255, 255, 0.2);
          border-radius: 12px;
          height: 30px;
          overflow: hidden;
          position: relative;
        }
        .progress-bar-fill {
          background: linear-gradient(90deg, #4ade80, #22c55e);
          height: 100%;
          width: 0%;
          transition: width 0.3s ease;
          display: flex;
          align-items: center;
          justify-content: center;
          color: white;
          font-weight: 700;
          font-size: 14px;
          font-family: system-ui, -apple-system, sans-serif;
        }
        .game-section {
          position: relative;
          background: rgba(255, 255, 255, 0.1);
          border-radius: 12px;
          padding: 20px;
          height: 300px;
          overflow: hidden;
        }
        .parcel-counter {
          position: absolute;
          top: 15px;
          right: 20px;
          background: rgba(0, 0, 0, 0.5);
          color: #fbbf24;
          padding: 10px 20px;
          border-radius: 8px;
          font-size: 24px;
          font-weight: 700;
          font-family: system-ui, -apple-system, sans-serif;
          z-index: 10;
        }
        .instructions {
          position: absolute;
          top: 15px;
          left: 20px;
          color: white;
          font-size: 14px;
          background: rgba(0, 0, 0, 0.5);
          padding: 8px 15px;
          border-radius: 8px;
          font-family: system-ui, -apple-system, sans-serif;
        }
        .van {
          position: absolute;
          bottom: 20px;
          width: 80px;
          height: 60px;
          cursor: pointer;
          transition: left 0.1s linear;
          z-index: 5;
          display: flex;
          align-items: center;
          justify-content: center;
          font-size: 50px;
          filter: drop-shadow(0 2px 4px rgba(0, 0, 0, 0.3));
        }
        .parcel {
          position: absolute;
          font-size: 35px;
          animation: fall linear;
          z-index: 1;
          filter: drop-shadow(0 2px 3px rgba(0, 0, 0, 0.2));
        }
        @keyframes fall {
          to {
            transform: translateY(300px);
          }
        }
      `;
      document.head.appendChild(style);
    }

    this.overlay = document.getElementById("loading-overlay");
    this.progressBar = document.getElementById("progress-bar");
    this.progressText = document.getElementById("progress-text");
    this.van = document.getElementById("van");
    this.gameArea = document.getElementById("game-area");
    this.parcelCollected = document.getElementById("parcel-collected");
  }

  init() {
    this.setupVanControls();
  }

  setupVanControls() {
    // Ensure DOM elements exist before setting up event listeners
    if (!this.van || !this.gameArea) {
      console.warn("LoadingScreen: DOM elements not ready, retrying setup...");
      setTimeout(() => this.setupVanControls(), 100);
      return;
    }

    document.addEventListener("keydown", (e) => {
      if (!this.isActive) return;
      if (e.key === "ArrowLeft") {
        this.vanPosition = Math.max(0, this.vanPosition - 5);
        this.updateVanPosition();
      } else if (e.key === "ArrowRight") {
        this.vanPosition = Math.min(100, this.vanPosition + 5);
        this.updateVanPosition();
      }
    });

    this.van.addEventListener("mousedown", (e) => {
      this.isDragging = true;
      e.preventDefault();
    });

    document.addEventListener("mousemove", (e) => {
      if (this.isDragging && this.isActive) {
        const rect = this.gameArea.getBoundingClientRect();
        const x = e.clientX - rect.left;
        this.vanPosition = Math.max(0, Math.min(100, (x / rect.width) * 100));
        this.updateVanPosition();
      }
    });

    document.addEventListener("mouseup", () => {
      this.isDragging = false;
    });

    this.van.addEventListener("touchstart", (e) => {
      this.isDragging = true;
      e.preventDefault();
    });

    document.addEventListener("touchmove", (e) => {
      if (this.isDragging && this.isActive) {
        const rect = this.gameArea.getBoundingClientRect();
        const touch = e.touches[0];
        const x = touch.clientX - rect.left;
        this.vanPosition = Math.max(0, Math.min(100, (x / rect.width) * 100));
        this.updateVanPosition();
      }
    });

    document.addEventListener("touchend", () => {
      this.isDragging = false;
    });
  }

  updateVanPosition() {
    if (this.van) {
      this.van.style.left = `calc(${this.vanPosition}% - 40px)`;
    }
  }

  spawnParcel() {
    if (!this.isActive || !this.gameArea) return;

    const parcel = document.createElement("div");
    parcel.className = "parcel";
    parcel.textContent = "📦";
    parcel.style.left = Math.random() * 90 + "%";
    parcel.style.top = "-35px";

    const duration = 2 + Math.random() * 2;
    parcel.style.animationDuration = duration + "s";

    this.gameArea.appendChild(parcel);
    this.parcelElements.push({
      element: parcel,
      x: parseFloat(parcel.style.left),
      startTime: Date.now(),
      duration: duration * 1000,
    });

    setTimeout(() => {
      if (parcel.parentNode) {
        parcel.remove();
      }
      this.parcelElements = this.parcelElements.filter(
        (p) => p.element !== parcel,
      );
    }, duration * 1000);
  }

  checkCollisions() {
    if (!this.isActive || !this.parcelCollected) return;

    this.parcelElements.forEach((parcelObj) => {
      const elapsed = Date.now() - parcelObj.startTime;
      const fallProgress = elapsed / parcelObj.duration;

      if (fallProgress > 0.8 && fallProgress < 0.95) {
        const parcelX = parcelObj.x;
        const vanLeft = this.vanPosition - 8;
        const vanRight = this.vanPosition + 8;

        if (parcelX >= vanLeft && parcelX <= vanRight) {
          if (parcelObj.element.parentNode) {
            parcelObj.element.remove();
            this.parcelCount += 1;
            this.parcelCollected.textContent = this.parcelCount;
            this.parcelElements = this.parcelElements.filter(
              (p) => p !== parcelObj,
            );
          }
        }
      }
    });
  }

  updateProgress(value) {
    this.progress = Math.min(100, Math.max(0, value));
    if (this.progressBar) {
      this.progressBar.style.width = this.progress + "%";
      this.progressBar.textContent = Math.round(this.progress) + "%";
    }
    if (this.progressText) {
      this.progressText.textContent = Math.round(this.progress) + "%";
    }

    if (this.progress >= 100) {
      setTimeout(() => this.hide(), 500);
    }
  }

  show() {
    this.isActive = true;
    if (this.overlay) {
      this.overlay.classList.remove("hidden");
    }
    this.reset();

    this.parcelSpawnInterval = setInterval(() => this.spawnParcel(), 800);
    this.collisionInterval = setInterval(() => this.checkCollisions(), 50);
  }

  hide() {
    this.isActive = false;
    if (this.overlay) {
      this.overlay.classList.add("hidden");
    }

    if (this.parcelSpawnInterval) {
      clearInterval(this.parcelSpawnInterval);
    }
    if (this.collisionInterval) {
      clearInterval(this.collisionInterval);
    }

    this.parcelElements.forEach((p) => {
      if (p.element.parentNode) {
        p.element.remove();
      }
    });
    this.parcelElements = [];
  }

  reset() {
    this.progress = 0;
    this.parcelCount = 0;
    this.vanPosition = 50;
    this.updateProgress(0);
    if (this.parcelCollected) {
      this.parcelCollected.textContent = "0";
    }
    this.updateVanPosition();
  }
}
