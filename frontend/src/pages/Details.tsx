import { Link } from 'react-router'
import type { Subsystem } from '../app/catalog'

export default function Details({ item }: { item: Subsystem }) {
  return <section className="message">
    <span className={'tile ' + item.tone}><item.icon /></span>
    <h1>DVM {item.name}</h1>
    <p>{item.label}</p>
    <p className="mt-3">Este subsistema está em planejamento. As funções operacionais ainda não estão disponíveis.</p>
    <Link to="/">Voltar ao início</Link>
  </section>
}
