import { createRoot } from 'react-dom/client'
import { BrowserRouter } from 'react-router'
import { App } from './app/routes/App'
import { Boundary } from './components/Boundary'
import './styles/index.css'

createRoot(document.getElementById('root')!).render(
  <Boundary>
    <BrowserRouter><App /></BrowserRouter>
  </Boundary>,
)
