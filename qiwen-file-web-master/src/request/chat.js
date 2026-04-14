import { get, post, put, axiosDelete } from './http'

const baseURL = process.env.VUE_APP_BASE_URL || '/api'

export const chat = (p) => post('/chat', p)
export const getChatHistory = (p) => get('/chat/history', p)
export const getSessions = (p) => get('/chat/sessions', p)
export const createSession = (p) => post('/chat/session', p)
export const deleteSession = (sessionId) => axiosDelete(`/chat/session/${sessionId}`)
export const clearHistory = (p) => axiosDelete('/chat/history', { data: p })
export const rateAnswer = (chatId, p) => post(`/chat/${chatId}/rating`, p)
export const updateSessionTitle = (sessionId, p) => put(`/chat/session/${sessionId}/title`, p)
export const updateSessionPinned = (sessionId, p) => put(`/chat/session/${sessionId}/pinned`, p)

export const getKbConfig = (kbId) => get('/chat/kb-config', { kbId })

export const getAdjustableParams = () => get('/chat/adjustable-params')

export const chatStream = async (params, onChunk, onStart, onError, onComplete) => {
  const token = localStorage.getItem('token')
  const controller = new AbortController()
  
  const requestParams = { ...params }
  
  try {
    const response = await fetch(`${baseURL}/chat`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        'token': token
      },
      body: JSON.stringify(requestParams),
      signal: controller.signal
    })
    
    if (!response.ok) {
      throw new Error(`HTTP error! status: ${response.status}`)
    }
    
    const reader = response.body.getReader()
    const decoder = new TextDecoder()
    let buffer = ''
    
    const processStream = async () => {
      let streaming = true
      while (streaming) {
        const { done, value } = await reader.read()
        if (done) {
          streaming = false
          onComplete?.()
          break
        }
        
        buffer += decoder.decode(value, { stream: true })
        const lines = buffer.split('\n')
        buffer = lines.pop() || ''
        
        for (const line of lines) {
          if (line.startsWith('event:')) {
            const eventType = line.substring(6).trim()
            const dataLine = lines[lines.indexOf(line) + 1]
            if (dataLine?.startsWith('data:')) {
              const data = dataLine.substring(5).trim()
              
              switch (eventType) {
                case 'start':
                  onStart?.(data)
                  break
                case 'chunk':
                  onChunk?.(data)
                  break
                case 'done':
                  onComplete?.(data)
                  break
                case 'error':
                  onError?.(data)
                  break
              }
            }
          } else if (line.startsWith('data:')) {
            const data = line.substring(5).trim()
            if (data && data !== '[DONE]') {
              onChunk?.(data)
            }
          }
        }
      }
    }
    
    await processStream()
    
    return {
      abort: () => controller.abort()
    }
  } catch (e) {
    if (e.name !== 'AbortError') {
      onError?.(e.message)
    }
    throw e
  }
}

export default {
  chat,
  getChatHistory,
  getSessions,
  createSession,
  deleteSession,
  clearHistory,
  rateAnswer,
  updateSessionTitle,
  updateSessionPinned,
  getKbConfig,
  getAdjustableParams,
  chatStream
}
