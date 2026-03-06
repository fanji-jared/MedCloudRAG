import Vue from 'vue'
import SummaryDialog from './SummaryDialog.vue'

const SummaryConstructor = Vue.extend(SummaryDialog)

let summaryInstance = null

const initInstanceSummary = (fileInfo) => {
  summaryInstance = new SummaryConstructor({
    el: document.createElement('div'),
    data() {
      return {
        fileInfo,
        visible: false
      }
    }
  })
}

const showSummaryDialog = (obj) => {
  if (summaryInstance !== null) {
    document.body.removeChild(summaryInstance.$el)
  }
  let { fileInfo } = obj
  return new Promise((resolve) => {
    initInstanceSummary(fileInfo)
    summaryInstance.callback = (res) => {
      resolve(res)
      if (res === 'cancel' && summaryInstance !== null) {
        document.body.removeChild(summaryInstance.$el)
        summaryInstance = null
      }
    }
    document.body.appendChild(summaryInstance.$el)
    Vue.nextTick(() => {
      summaryInstance.visible = true
    })
  })
}

export default showSummaryDialog
