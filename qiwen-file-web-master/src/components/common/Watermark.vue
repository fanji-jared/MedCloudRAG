<template>
  <div class="watermark-wrapper">
    <slot></slot>
  </div>
</template>

<script>
import { mapGetters } from 'vuex'

export default {
  name: 'Watermark',
  
  props: {
    show: {
      type: Boolean,
      default: true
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
    ...mapGetters('watermark', [
      'watermarkConfig',
      'isWatermarkEnabled',
      'watermarkStyle',
      'watermarkContent',
      'watermarkSecurity'
    ]),
    
    shouldShowWatermark() {
      return this.show && this.isWatermarkEnabled
    },
    
    watermarkText() {
      if (!this.shouldShowWatermark) return ''
      
      const lines = []
      const content = this.watermarkContent || {}
      
      if (content.customText) {
        lines.push(content.customText)
      }
      
      if (content.showUsername && this.username) {
        if (content.showUserId && this.userId) {
          lines.push(`用户：${this.username} (ID: ${this.userId})`)
        } else {
          lines.push(`用户：${this.username}`)
        }
      } else if (content.showUserId && this.userId) {
        lines.push(`ID: ${this.userId}`)
      }
      
      if (content.showTime) {
        lines.push(`时间：${this.currentTime}`)
      }
      
      if (content.showIp && this.ip) {
        lines.push(`IP：${this.ip}`)
      }
      
      return lines.join('\n')
    },
    
    computedColor() {
      const style = this.watermarkStyle || {}
      const opacity = style.opacity || 0.1
      const color = style.fontColor || '#000000'
      
      const r = parseInt(color.slice(1, 3), 16)
      const g = parseInt(color.slice(3, 5), 16)
      const b = parseInt(color.slice(5, 7), 16)
      
      return `rgba(${r}, ${g}, ${b}, ${opacity})`
    }
  },
  
  mounted() {
    this.$store.dispatch('watermark/loadWatermarkConfig').then(() => {
      if (this.shouldShowWatermark) {
        this.updateTime()
        this.createWatermark()
        this.startTimer()
        if (this.watermarkSecurity && this.watermarkSecurity.antiDelete) {
          this.setupObserver()
        }
      }
    })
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
      if (!this.shouldShowWatermark) {
        this.removeWatermark()
        return
      }
      
      const style = this.watermarkStyle || {}
      const canvas = document.createElement('canvas')
      const ctx = canvas.getContext('2d')
      
      const fontSize = style.fontSize || 14
      ctx.font = `${fontSize}px Arial, sans-serif`
      const textLines = this.watermarkText.split('\n')
      const lineHeight = fontSize * 1.5
      const maxWidth = Math.max(...textLines.map(line => ctx.measureText(line).width))
      
      const canvasWidth = maxWidth + 50
      const canvasHeight = textLines.length * lineHeight + 30
      
      canvas.width = canvasWidth
      canvas.height = canvasHeight
      
      ctx.font = `${fontSize}px Arial, sans-serif`
      ctx.fillStyle = this.computedColor
      ctx.textAlign = 'center'
      ctx.textBaseline = 'middle'
      
      const rotate = style.rotate || -20
      ctx.translate(canvasWidth / 2, canvasHeight / 2)
      ctx.rotate((rotate * Math.PI) / 180)
      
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
        z-index: ${style.zIndex || 9999};
        background-image: url(${dataUrl});
        background-repeat: repeat;
        background-position: ${(style.gapX || 200) / 2}px ${(style.gapY || 150) / 2}px;
        background-size: ${style.gapX || 200}px ${style.gapY || 150}px;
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
      const interval = (this.watermarkSecurity && this.watermarkSecurity.updateTimeInterval) || 1000
      this.timer = setInterval(() => {
        this.updateTime()
        this.createWatermark()
      }, interval)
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
    shouldShowWatermark(val) {
      if (val) {
        this.updateTime()
        this.createWatermark()
        this.startTimer()
        if (this.watermarkSecurity && this.watermarkSecurity.antiDelete) {
          this.setupObserver()
        }
      } else {
        this.stopTimer()
        this.disconnectObserver()
        this.removeWatermark()
      }
    },
    watermarkConfig: {
      handler() {
        this.createWatermark()
      },
      deep: true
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
  display: inline-block;
  width: 0;
  height: 0;
}
</style>
