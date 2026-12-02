import { createRoot } from 'react-dom/client'
import App from './App'
import './index.css'

// StrictMode не використовується: у режимі розробки він монтує компоненти двічі,
// і Unity встигає запуститись двічі на одному canvas.
createRoot(document.getElementById('root')!).render(<App />)
