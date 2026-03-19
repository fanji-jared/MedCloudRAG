<template>
  <div class="parse-mode-select">
    <el-select v-model="selectedMode" @change="handleChange" placeholder="请选择解析模式" style="width: 100%">
      <el-option
        v-for="mode in modes"
        :key="mode.value"
        :label="mode.label"
        :value="mode.value"
      />
    </el-select>
  </div>
</template>

<script>
import { fetchRagConfig, getDefaultChunkMethods } from '@/hooks/useRagConfig'

export default {
  name: 'ParseModeSelect',
  props: {
    value: {
      type: String,
      default: 'naive'
    },
    chunkMethods: {
      type: Array,
      default: null
    }
  },
  data() {
    return {
      selectedMode: this.value,
      localChunkMethods: []
    }
  },
  computed: {
    modes() {
      const methods = this.chunkMethods || this.localChunkMethods
      if (!methods || methods.length === 0) {
        return getDefaultChunkMethods()
      }
      return methods.map(method => ({
        value: method.value,
        label: method.label || method.name
      }))
    }
  },
  watch: {
    value(newVal) {
      this.selectedMode = newVal
    }
  },
  methods: {
    handleChange(val) {
      this.$emit('input', val)
      this.$emit('change', val)
    }
  },
  async mounted() {
    if (!this.chunkMethods) {
      try {
        const config = await fetchRagConfig()
        this.localChunkMethods = config.chunkMethods || getDefaultChunkMethods()
      } catch (e) {
        console.error('加载分块方法失败:', e)
        this.localChunkMethods = getDefaultChunkMethods()
      }
    }
  }
}
</script>

<style lang="stylus" scoped>
.parse-mode-select {
  width: 100%;
}
</style>
