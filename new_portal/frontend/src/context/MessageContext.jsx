import React, { createContext, useContext, useState } from 'react'

const MessageContext = createContext()

export const useMessage = () => {
  const context = useContext(MessageContext)
  if (!context) {
    throw new Error('useMessage must be used within MessageProvider')
  }
  return context
}

export const MessageProvider = ({ children }) => {
  const [messages, setMessages] = useState([])

  const addMessage = (message, type = 'info', duration = 5000) => {
    const id = Date.now() + Math.random()
    const newMessage = { id, message, type, timestamp: Date.now() }
    
    setMessages(prev => [...prev, newMessage])
    
    if (duration > 0) {
      setTimeout(() => {
        removeMessage(id)
      }, duration)
    }
  }

  const removeMessage = (id) => {
    setMessages(prev => prev.filter(msg => msg.id !== id))
  }

  const clearMessages = () => {
    setMessages([])
  }

  const showSuccess = (message, duration) => addMessage(message, 'success', duration)
  const showError = (message, duration) => addMessage(message, 'error', duration)
  const showWarning = (message, duration) => addMessage(message, 'warning', duration)
  const showInfo = (message, duration) => addMessage(message, 'info', duration)

  return (
    <MessageContext.Provider value={{
      messages,
      addMessage,
      removeMessage,
      clearMessages,
      showSuccess,
      showError,
      showWarning,
      showInfo
    }}>
      {children}
    </MessageContext.Provider>
  )
}