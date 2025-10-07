import React, { createContext, useContext, useState } from 'react'

const ConfirmContext = createContext()

export const useConfirm = () => {
  const context = useContext(ConfirmContext)
  if (!context) {
    throw new Error('useConfirm must be used within ConfirmProvider')
  }
  return context
}

export const ConfirmProvider = ({ children }) => {
  const [confirmState, setConfirmState] = useState({
    isOpen: false,
    title: '',
    message: '',
    onConfirm: null,
    onCancel: null
  })

  const confirm = (message, title = 'Confirm Action') => {
    return new Promise((resolve) => {
      setConfirmState({
        isOpen: true,
        title,
        message,
        onConfirm: () => {
          setConfirmState(prev => ({ ...prev, isOpen: false }))
          resolve(true)
        },
        onCancel: () => {
          setConfirmState(prev => ({ ...prev, isOpen: false }))
          resolve(false)
        }
      })
    })
  }

  const ConfirmDialog = () => {
    if (!confirmState.isOpen) return null

    return (
      <div className="modal">
        <div className="modal-content" style={{ maxWidth: '400px' }}>
          <h3 style={{ marginBottom: '16px' }}>{confirmState.title}</h3>
          <p style={{ marginBottom: '24px', color: 'var(--text-muted)' }}>
            {confirmState.message}
          </p>
          <div style={{ display: 'flex', gap: '12px', justifyContent: 'flex-end' }}>
            <button 
              className="btn btn-secondary" 
              onClick={confirmState.onCancel}
            >
              Cancel
            </button>
            <button 
              className="btn btn-danger" 
              onClick={confirmState.onConfirm}
            >
              Confirm
            </button>
          </div>
        </div>
      </div>
    )
  }

  return (
    <ConfirmContext.Provider value={{ confirm }}>
      {children}
      <ConfirmDialog />
    </ConfirmContext.Provider>
  )
}