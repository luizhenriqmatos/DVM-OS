// Malha decorativa em perspectiva, sem coordenadas geográficas.
export function Orbit() {
  return <svg aria-hidden="true" viewBox="0 0 440 200" className="orbit">
    <defs>
      <pattern id="grid" width="18" height="18" patternUnits="userSpaceOnUse">
        <circle cx="1" cy="1" r="1" fill="#7cdeff" opacity=".35"/>
      </pattern>
      <radialGradient id="sphere" cx=".75" cy=".25" r=".8">
        <stop stopColor="#29d4fd" stopOpacity=".52"/>
        <stop offset="1" stopColor="#066ada" stopOpacity=".05"/>
      </radialGradient>
    </defs>
    <rect width="440" height="200" fill="url(#grid)"/>
    <g transform="translate(265 120) rotate(-22)" stroke="#6ceaff" fill="none">
      <circle r="112" fill="url(#sphere)" strokeOpacity=".6"/>
      <g strokeOpacity=".55" strokeWidth="1.6" strokeDasharray="1 4">
        {Array.from({ length: 23 }, (_, i) => {
          const angle = (i - 11) * Math.PI / 24
          return <g key={i}>
            <ellipse rx={112 * Math.cos(angle)} ry="112" opacity={angle < 0 ? 0 : 1}/>
            <path d={`M ${-112*Math.cos(angle)} ${112*Math.sin(angle)} a ${112*Math.cos(angle)} 16 0 0 0 ${224*Math.cos(angle)} 0`}/>
          </g>
        })}
      </g>
      <ellipse rx="194" ry="42" strokeOpacity=".7"/>
      <ellipse rx="176" ry="55" transform="rotate(52)" strokeOpacity=".42"/>
      <circle r="131" strokeDasharray="2 8" strokeOpacity=".6"/>
      {[[150,27],[-146,-28],[-79,-74],[86,-9]].map(([x,y]) =>
        <g key={x} transform={`translate(${x} ${y})`}>
          <circle r="9" fill="#29dfff" opacity=".22"/><circle r="3.5" fill="white"/>
        </g>)}
    </g>
  </svg>
}
