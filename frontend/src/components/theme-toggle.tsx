import { Moon, Sun } from 'lucide-react'
import { useState } from 'react'
import { Button } from '@/components/ui/button'

export function ThemeToggle() {
  const [dark, setDark] = useState(() => document.documentElement.classList.contains('dark'))

  function toggle() {
    document.documentElement.classList.toggle('dark', !dark)
    localStorage.setItem('theme', dark ? 'light' : 'dark')
    setDark(!dark)
  }

  return (
    <Button variant="ghost" size="icon" onClick={toggle} aria-label={dark ? 'Thème clair' : 'Thème sombre'}>
      {dark ? <Sun /> : <Moon />}
    </Button>
  )
}
