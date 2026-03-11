<template>
  <div class="watermark-wrapper">
    <slot></slot>
  </div>
</template>

<script>
export default {
  name: 'Watermark',
  
  props: {
    show: {
      type: Boolean,
      default: true
    },
    text: {
      type: String,
      default: ''
    },
    userId: {
      type: [String, Number],
      default: ''
    },
    username: {
      type: String,
      default: ''
    },
    ip: {
      type: String,
      default: ''
    },
    fontSize: {
      type: Number,
      default: 14
    },
    color: {
      type: String,
      default: 'rgba(0, 0, 0, 0.1)'
    },
    rotate: {
      type: Number,
      default: -20
    },
    gapX: {
      type: Number,
      default: 200
    },
    gapY: {
      type: Number,
      default: 150
    }
  },
  
  data() {
    return {
      watermarkDiv: null,
      observer: null,
      currentTime: '',
      timer: null
    }
  },
  
  computed: {
    watermarkText() {
      const lines = []
      if (this.username) {
        lines.push(`用户：${this.username} (ID: ${this.userId})`)
      }
      lines.push(`时间：${this.currentTime}`)
      if (this.ip) {
        lines.push(`IP：${this.ip}`)
      }
      return lines.join('\n')
    }
  },
  
  mounted() {
    if (this.show) {
      this.updateTime()
      this.createWatermark()
      this.startTimer()
      this.setupObserver()
    }
  },
  
  beforeDestroy() {
    this.stopTimer()
    this.disconnectObserver()
    this.removeWatermark()
  },
  
  methods: {
    updateTime() {
      const now = new Date()
      const year = now.getFullYear()
      const month = String(now.getMonth() + 1).padStart(2, '0')
      const day = String(now.getDate()).padStart(2, '0')
      const hours = String(now.getHours()).padStart(2, '0')
      const minutes = String(now.getMinutes()).padStart(2, '0')
      const seconds = String(now.getSeconds()).padStart(2, '0')
      this.currentTime = `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`
    },
    
    createWatermark() {
      if (!this.show) {
        this.removeWatermark()
        return
      }
      
      const canvas = document.createElement('canvas')
      const ctx = canvas.getContext('2d')
      
      ctx.font = `${this.fontSize}px Arial, sans-serif`
      const textLines = this.watermarkText.split('\n')
      const lineHeight = this.fontSize * 1.5
      const maxWidth = Math.max(...textLines.map(line => ctx.measureText(line).width))
      
      const canvasWidth = maxWidth + 50
      const canvasHeight = textLines.length * lineHeight + 30
      
      canvas.width = canvasWidth
      canvas.height = canvasHeight
      
      ctx.font = `${this.fontSize}px Arial, sans-serif`
      ctx.fillStyle = this.color
      ctx.textAlign = 'center'
      ctx.textBaseline = 'middle'
      
      ctx.translate(canvasWidth / 2, canvasHeight / 2)
      ctx.rotate((this.rotate * Math.PI) / 180)
      
      textLines.forEach((line, index) => {
        const y = (index - (textLines.length - 1) / 2) * lineHeight
        ctx.fillText(line, 0, y)
      })
      
      const dataUrl = canvas.toDataURL('image/png')
      
      this.removeWatermark()
      
      const watermarkDiv = document.createElement('div')
      watermarkDiv.className = 'watermark-layer'
      watermarkDiv.setAttribute('data-watermark', 'true')
      watermarkDiv.style.cssText = `
        position: fixed;
        top: 0;
        left: 0;
        width: 100vw;
        height: 100vh;
        pointer-events: none;
        z-index: 9999;
        background-image: url(${dataUrl});
        background-repeat: repeat;
        background-position: ${this.gapX / 2}px ${this.gapY / 2}px;
        background-size: ${this.gapX}px ${this.gapY}px;
        user-select: none;
        -webkit-user-select: none;
        -moz-user-select: none;
        -ms-user-select: none;
      `
      
      document.body.appendChild(watermarkDiv)
      this.watermarkDiv = watermarkDiv
    },
    
    removeWatermark() {
      if (this.watermarkDiv && this.watermarkDiv.parentNode) {
        this.watermarkDiv.parentNode.removeChild(this.watermarkDiv)
        this.watermarkDiv = null
      }
    },
    
    startTimer() {
      this.timer = setInterval(() => {
        this.updateTime()
        this.createWatermark()
      }, 1000)
    },
    
    stopTimer() {
      if (this.timer) {
        clearInterval(this.timer)
        this.timer = null
      }
    },
    
    setupObserver() {
      this.observer = new MutationObserver((mutations) => {
        mutations.forEach((mutation) => {
          if (mutation.type === 'childList') {
            const removed = Array.from(mutation.removedNodes)
            if (removed.includes(this.watermarkDiv) || 
                (this.watermarkDiv && removed.some(node => node.contains && node.contains(this.watermarkDiv)))) {
              this.createWatermark()
            }
          }
          if (mutation.type === 'attributes' && mutation.target === this.watermarkDiv) {
            this.createWatermark()
          }
          if (mutation.type === 'attributes' && 
              mutation.target.getAttribute && 
              mutation.target.getAttribute('data-watermark') === 'true') {
            this.createWatermark()
          }
        })
      })
      
      this.observer.observe(document.body, {
        childList: true,
        subtree: true,
        attributes: true,
        attributeFilter: ['style', 'class', 'data-watermark']
      })
    },
    
    disconnectObserver() {
      if (this.observer) {
        this.observer.disconnect()
        this.observer = null
      }
    }
  },
  
  watch: {
    show(val) {
      if (val) {
        this.updateTime()
        this.createWatermark()
        this.startTimer()
        this.setupObserver()
      } else {
        this.stopTimer()
        this.disconnectObserver()
        this.removeWatermark()
      }
    },
    userId() {
      this.createWatermark()
    },
    username() {
      this.createWatermark()
    },
    ip() {
      this.createWatermark()
    }
  }
}
</script>

<style scoped>
.watermark-wrapper {
  width: 100%;
  height: 100%;
}
</style>
