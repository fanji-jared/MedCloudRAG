export function createSSEConnection(options) {
  const {
    url,
    method = 'POST',
    headers = {},
    body = null,
    onMessage,
    onComplete,
    onError,
    onOpen
  } = options

  let controller = new AbortController()
  let reader = null

  async function start() {
    try {
      const response = await fetch(url, {
        method,
        headers: {
          'Content-Type': 'application/json',
          ...headers
        },
        body: body ? JSON.stringify(body) : null,
        signal: controller.signal
      })

      if (!response.ok) {
        throw new Error(`HTTP error! status: ${response.status}`)
      }

      if (onOpen) {
        onOpen()
      }

      reader = response.body.getReader()
      const decoder = new TextDecoder()
      let buffer = ''
      let done = false

      while (!done) {
        const result = await reader.read()
        done = result.done
        
        if (done) {
          if (buffer.trim()) {
            processMessage(buffer, onMessage)
          }
          if (onComplete) {
            onComplete()
          }
          break
        }

        buffer += decoder.decode(result.value, { stream: true })
        const lines = buffer.split('\n')
        buffer = lines.pop() || ''

        for (const line of lines) {
          if (line.trim()) {
            processMessage(line, onMessage)
          }
        }
      }
    } catch (error) {
      if (error.name !== 'AbortError' && onError) {
        onError(error)
      }
    }
  }

  function processMessage(line, handler) {
    if (line.startsWith('data: ')) {
      const data = line.slice(6)
      try {
        const parsed = JSON.parse(data)
        if (handler) {
          handler(parsed)
        }
      } catch (e) {
        if (handler) {
          handler({ content: data })
        }
      }
    } else if (line.startsWith('event: ')) {
      // Handle event type if needed
    }
  }

  function cancel() {
    controller.abort()
    if (reader) {
      reader.cancel()
    }
  }

  start()

  return {
    cancel
  }
}

export function createEventSourceConnection(url, options = {}) {
  const {
    onMessage,
    onError,
    onOpen
  } = options

  const eventSource = new EventSource(url)

  eventSource.onopen = () => {
    if (onOpen) {
      onOpen()
    }
  }

  eventSource.onmessage = (event) => {
    try {
      const data = JSON.parse(event.data)
      if (onMessage) {
        onMessage(data)
      }
    } catch (e) {
      if (onMessage) {
        onMessage({ content: event.data })
      }
    }
  }

  eventSource.onerror = (error) => {
    eventSource.close()
    if (onError) {
      onError(error)
    }
  }

  return {
    close: () => eventSource.close()
  }
}

export function mockStreamResponse(content, onChunk, delay = 50) {
  return new Promise((resolve) => {
    const chunks = content.split('')
    let index = 0
    
    const interval = setInterval(() => {
      if (index >= chunks.length) {
        clearInterval(interval)
        resolve()
        return
      }
      
      onChunk(chunks[index])
      index++
    }, delay)
  })
}
