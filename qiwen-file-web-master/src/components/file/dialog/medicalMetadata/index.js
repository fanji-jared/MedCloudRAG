import Vue from 'vue'
import MedicalMetadataDialog from './MedicalMetadataDialog.vue'

const MedicalMetadataConstructor = Vue.extend(MedicalMetadataDialog)

let medicalMetadataInstance = null

const initInstanceMedicalMetadata = (fileInfo) => {
  medicalMetadataInstance = new MedicalMetadataConstructor({
    el: document.createElement('div'),
    data() {
      return {
        fileInfo,
        visible: false
      }
    }
  })
}

const showMedicalMetadataDialog = (obj) => {
  if (medicalMetadataInstance !== null) {
    document.body.removeChild(medicalMetadataInstance.$el)
  }
  let { fileInfo } = obj
  return new Promise((resolve) => {
    initInstanceMedicalMetadata(fileInfo)
    medicalMetadataInstance.callback = (res) => {
      resolve(res)
      if (res === 'cancel' && medicalMetadataInstance !== null) {
        document.body.removeChild(medicalMetadataInstance.$el)
        medicalMetadataInstance = null
      }
    }
    document.body.appendChild(medicalMetadataInstance.$el)
    Vue.nextTick(() => {
      medicalMetadataInstance.visible = true
    })
  })
}

export default showMedicalMetadataDialog
