import { Component, type ReactNode } from 'react'

export class Boundary extends Component<{ children: ReactNode }> {
  state = { failed: false }
  static getDerivedStateFromError() {
    return { failed: true }
  }
  render() {
    if (!this.state.failed) return this.props.children
    return <section role="alert" className="message">
      <h1>Não foi possível carregar a página</h1>
      <button onClick={() => window.location.reload()}>Tentar novamente</button>
    </section>
  }
}
