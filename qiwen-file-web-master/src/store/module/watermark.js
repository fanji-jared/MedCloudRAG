import { getPublicWatermarkConfig } from '@/request/watermark'

const defaultConfig = {
  enabled: true,
  scope: 'global',
  content: {
    showUsername: true,
    showUserId: true,
    showTime: true,
    showIp: true,
    customText: ''
  },
  style: {
    fontSize: 14,
    fontColor: '#000000',
    opacity: 0.1,
    rotate: -20,
    gapX: 200,
    gapY: 150,
    zIndex: 9999
  },
  security: {
    antiDelete: true,
    updateTimeInterval: 1000
  }
}

export default {
  namespaced: true,
  
  state: {
    config: { ...defaultConfig },
    loaded: false
  },
  
  getters: {
    watermarkConfig: state => state.config,
    isWatermarkEnabled: state => state.config.enabled,
    watermarkStyle: state => state.config.style,
    watermarkContent: state => state.config.content,
    watermarkSecurity: state => state.config.security
  },
  
  mutations: {
    SET_WATERMARK_CONFIG(state, config) {
      state.config = { ...defaultConfig, ...config }
      state.loaded = true
    },
    RESET_WATERMARK_CONFIG(state) {
      state.config = { ...defaultConfig }
    }
  },
  
  actions: {
    async loadWatermarkConfig({ commit }) {
      try {
        const res = await getPublicWatermarkConfig()
        if (res.code === 200 || res.success) {
          commit('SET_WATERMARK_CONFIG', res.data)
        }
      } catch (e) {
        console.warn('加载水印配置失败，使用默认配置')
        commit('RESET_WATERMARK_CONFIG')
      }
    },
    
    updateWatermarkConfig({ commit }, config) {
      commit('SET_WATERMARK_CONFIG', config)
    }
  }
}
