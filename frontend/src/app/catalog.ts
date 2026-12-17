import {
  Boxes, Ticket, MonitorPlay, MapPinned, ChartNoAxesCombined, Network,
  CalendarDays, BookOpen, ChartPie, Wrench, Blocks,
} from 'lucide-react'

export const catalog = [
  { name: 'Assets', label: 'Gestão de ativos', icon: Boxes, tone: 'blue' },
  { name: 'Tickets', label: 'Chamados técnicos', icon: Ticket, tone: 'purple' },
  { name: 'Monitor', label: 'Videomonitoramento', icon: MonitorPlay, tone: 'teal' },
  { name: 'Map', label: 'Mapa de equipamentos', icon: MapPinned, tone: 'green' },
  { name: 'Reports', label: 'Relatórios gerenciais', icon: ChartNoAxesCombined, tone: 'orange' },
  { name: 'Network', label: 'Infraestrutura de rede', icon: Network, tone: 'blue' },
  { name: 'Events', label: 'Registro de ocorrências', icon: CalendarDays, tone: 'pink' },
  { name: 'Knowledge', label: 'Base de conhecimento', icon: BookOpen, tone: 'purple' },
  { name: 'Analytics', label: 'Análise de indicadores', icon: ChartPie, tone: 'teal' },
  { name: 'Maintenance', label: 'Manutenção de ativos', icon: Wrench, tone: 'orange' },
  { name: 'Integrations', label: 'Integrações de sistemas', icon: Blocks, tone: 'blue' },
].map(item => ({ ...item, path: '/' + item.name.toLowerCase() }))

export type Subsystem = typeof catalog[number]
