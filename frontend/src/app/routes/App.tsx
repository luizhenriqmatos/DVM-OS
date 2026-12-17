import { lazy, Suspense } from 'react'
import { Routes, Route, Link, useLocation } from 'react-router'
import { catalog } from '../catalog'
import { Shell } from '../../layout/Shell'
import { Boundary } from '../../components/Boundary'
import { Home } from '../../pages/Home'

const Details = lazy(() => import('../../pages/Details'))

export function App() {
  const { pathname } = useLocation()
  return <Shell>
    <Boundary key={pathname}>
      <Suspense fallback={<p role="status">Carregando página…</p>}>
        <Routes>
          <Route path="/" element={<Home />} />
          {catalog.map(item => <Route key={item.path} path={item.path} element={<Details item={item} />} />)}
          <Route path="*" element={<section className="message">
            <p>404</p><h1>Página não encontrada</h1><Link to="/">Voltar ao início</Link>
          </section>} />
        </Routes>
      </Suspense>
    </Boundary>
  </Shell>
}
