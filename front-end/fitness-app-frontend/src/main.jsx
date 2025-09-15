import React from 'react'
import ReactDOM from 'react-dom/client'

import { Provider } from 'react-redux'
import { store } from './store/store'
import { AuthProvider } from 'react-oauth2-code-pkce'
import App from './App'
import { authConfig } from './authConfig'
import { BrowserRouter } from 'react-router'

// As of React 18
const root = ReactDOM.createRoot(document.getElementById('root'))
root.render(
  
    <Provider store={store}>
      <AuthProvider 
        authConfig={authConfig}
        loadingComponent={<div>Loading...</div>}
      >
        <BrowserRouter>
          <App />
        </BrowserRouter> 
      </AuthProvider>
    </Provider>

)