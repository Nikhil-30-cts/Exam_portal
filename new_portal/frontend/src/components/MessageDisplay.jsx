import React from 'react'
import { useMessage } from '../context/MessageContext'
import { useTheme } from '../context/ThemeContext'

const MessageDisplay = () => {
  const { messages, removeMessage } = useMessage()
  const { colors } = useTheme()

  if (messages.length === 0) return null

  return (
    <div className="message-container">
      {messages.map(msg => (
        <div
          key={msg.id}
          className="message-item"
          style={{
            backgroundColor: getMessageColor(msg.type, colors)
          }}
        >
          <span style={{ flex: 1 }}>{msg.message}</span>
          <button
            onClick={() => removeMessage(msg.id)}
            className="message-close"
          >
            ×
          </button>
        </div>
      ))}
    </div>
  )
}

const getMessageColor = (type, colors) => {
  switch (type) {
    case 'success': return '#28a745'
    case 'error': return '#dc3545'
    case 'warning': return '#ffc107'
    case 'info': return '#17a2b8'
    default: return colors.primary
  }
}



export default MessageDisplay