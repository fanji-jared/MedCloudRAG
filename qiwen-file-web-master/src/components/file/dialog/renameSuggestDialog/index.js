import Vue from 'vue'
import RenameSuggestDialog from './RenameSuggestDialog.vue'

const RenameSuggestConstructor = Vue.extend(RenameSuggestDialog)

let renameSuggestInstance = null

const initInstanceRenameSuggest = (fileInfo) => {
  renameSuggestInstance = new RenameSuggestConstructor({
    el: document.createElement('div'),
    data() {
      return {
        fileInfo,
        visible: false
      }
    }
  })
}

const showRenameSuggestDialog = (obj) => {
  if (renameSuggestInstance !== null) {
    document.body.removeChild(renameSuggestInstance.$el)
  }
  let { fileInfo } = obj
  return new Promise((resolve) => {
    initInstanceRenameSuggest(fileInfo)
    renameSuggestInstance.callback = (res) => {
      resolve(res)
      if (res === 'cancel' && renameSuggestInstance !== null) {
        document.body.removeChild(renameSuggestInstance.$el)
        renameSuggestInstance = null
      }
    }
    document.body.appendChild(renameSuggestInstance.$el)
    Vue.nextTick(() => {
      renameSuggestInstance.visible = true
    })
  })
}

export default showRenameSuggestDialog
