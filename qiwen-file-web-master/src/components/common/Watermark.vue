<template>
  <div class="watermark-container" ref="container">
    <slot></slot>
    <div class="watermark-layer" v-if="showWatermark" :style="watermarkStyle">
      <div 
        class="watermark-item" 
        v-for="i in count" 
        :key="i"
        :style="itemStyle"
      >
        {{ watermarkText }}
      </div>
    </div>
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
      default: 100
    },
    gapY: {
      type: Number,
      default: 100
    },
    zIndex: {
      type: Number,
      default: 9999
    }
  },
  data() {
    return {
      count: 50
    }
  },
  computed: {
    showWatermark() {
      return this.show && this.watermarkText
    },
    watermarkText() {
      return this.text || this.getDefaultText()
    },
    watermarkStyle() {
      return {
        position: 'absolute',
        top: 0,
        left: 0,
        width: '100%',
        height: '100%',
        pointerEvents: 'none',
        zIndex: this.zIndex,
        overflow: 'hidden'
      }
    },
    itemStyle() {
      return {
        position: 'absolute',
        fontSize: this.fontSize + 'px',
        color: this.color,
        transform: `rotate(${this.rotate}deg)`,
        whiteSpace: 'nowrap',
        userSelect: 'none'
      }
    }
  },
  mounted() {
    this.calculateCount()
    window.addEventListener('resize', this.calculateCount)
  },
  beforeDestroy() {
    window.removeEventListener('resize', this.calculateCount)
  },
  methods: {
    getDefaultText() {
      const userInfo = this.$store?.getters?.userInfo
      const username = userInfo?.realName || userInfo?.username || '用户'
      const time = new Date().toLocaleString('zh-CN', {
        year: 'numeric',
        month: '2-digit',
        day: '2-digit',
        hour: '2-digit',
        minute: '2-digit'
      })
      return `${username} ${time}`
    },
    calculateCount() {
      const container = this.$refs.container
      if (container) {
        const width = container.offsetWidth
        const height = container.offsetHeight
        const cols = Math.ceil(width / this.gapX) + 1
        const rows = Math.ceil(height / this.gapY) + 1
        this.count = cols * rows
      }
    }
  },
  watch: {
    show() {
      this.$nextTick(() => {
        this.calculateCount()
      })
    }
  }
}
</script>

<style lang="stylus" scoped>
.watermark-container
  position relative
  width 100%
  height 100%
  
  .watermark-layer
    pointer-events none
    
    .watermark-item
      font-family Arial, sans-serif
</style>
