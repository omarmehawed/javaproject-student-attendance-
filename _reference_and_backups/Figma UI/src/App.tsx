import { useEffect, useRef, useState } from 'react'
import type { FormEvent, ReactNode } from 'react'

const paths: Record<string, ReactNode> = {
  logo: <><path d="m2 9 10-5 10 5-10 5L2 9Z"/><path d="M6 11v5.5c2 2 4.1 2.8 6 2.8M22 9v4m-8 4 2.5 2.5L21 15"/></>,
  overview: <><rect x="3.5" y="3.5" width="7" height="7" rx="1.1"/><rect x="13.5" y="3.5" width="7" height="7" rx="1.1"/><rect x="3.5" y="13.5" width="7" height="7" rx="1.1"/><rect x="13.5" y="13.5" width="7" height="7" rx="1.1"/></>,
  students: <><path d="M16 21v-2a4 4 0 0 0-4-4H7a4 4 0 0 0-4 4v2m18 0v-2a4 4 0 0 0-3-3.9M15.7 3.2a4 4 0 0 1 0 7.6"/><circle cx="9.5" cy="7" r="4"/></>,
  teachers: <><rect x="4" y="4" width="16" height="16" rx="2"/><circle cx="12" cy="10" r="2.3"/><path d="M8 16a4 4 0 0 1 8 0"/></>,
  courses: <><path d="M12 6c-2.5-2-6-2.5-9-1v13c3-1.5 6.5-1 9 1 2.5-2 6-2.5 9-1V5c-3-1.5-6.5-1-9 1Zm0 0v13"/></>,
  sessions: <><rect x="3" y="5" width="18" height="16" rx="2"/><path d="M7 3v4m10-4v4M3 10h18m-13 5h2m4 0h2"/></>,
  attendance: <><rect x="5" y="5" width="14" height="16" rx="2"/><rect x="9" y="3" width="6" height="4" rx="1"/><path d="m9 14 2 2 4-4"/></>,
  reports: <><path d="M4 4v15a1 1 0 0 0 1 1h15M9 16v-4m5 4V8m5 8V5"/></>,
  logout: <><path d="M11 5H5a1 1 0 0 0-1 1v12a1 1 0 0 0 1 1h6m3-12 5 5-5 5m5-5H9"/></>,
  home: <><path d="m3 10 9-7 9 7m-2-1v11H5V9m5 11v-6h4v6"/></>,
  right: <path d="m9 6 6 6-6 6"/>,
  left: <path d="m15 6-6 6 6 6"/>,
  down: <path d="m6 9 6 6 6-6"/>,
  plus: <path d="M12 5v14M5 12h14"/>,
  arrow: <path d="M4 12h15m-6-6 6 6-6 6"/>,
  warning: <><path d="m10.4 4.7-7 12.2A1.8 1.8 0 0 0 5 19.6h14a1.8 1.8 0 0 0 1.6-2.7l-7-12.2a1.8 1.8 0 0 0-3.2 0Z"/><path d="M12 9v4m0 3h.01"/></>,
  info: <><circle cx="12" cy="12" r="9"/><path d="M12 11v5m0-8h.01"/></>,
  search: <><circle cx="10.6" cy="10.6" r="5.9"/><path d="m15 15 5 5"/></>,
  more: <><circle cx="5" cy="12" r="1"/><circle cx="12" cy="12" r="1"/><circle cx="19" cy="12" r="1"/></>,
  close: <path d="m6 6 12 12M6 18 18 6"/>,
  check: <path d="m5 12 4 4 10-10"/>,
  eye: <><path d="M2 12s3.6-6 10-6 10 6 10 6-3.6 6-10 6-10-6-10-6Z"/><circle cx="12" cy="12" r="2.5"/></>,
  hide: <><path d="m4 4 16 16M9 6.4a11 11 0 0 1 3-.4c6.4 0 10 6 10 6a14 14 0 0 1-3 3.3M6 7.7A15 15 0 0 0 2 12s3.6 6 10 6a12 12 0 0 0 4-.7"/></>,
  style: <><rect x="4" y="4" width="16" height="16" rx="2"/><path d="M4 10h16m-10 0v10"/></>,
  inbox: <><path d="M3 14 6 5h12l3 9v5H3v-5Zm0 0h5l1.5 2h5l1.5-2h5"/></>,
}

function Icon({ name, size = 20, className = '' }: { name: string; size?: number; className?: string }) {
  return <svg className={`shrink-0 ${className}`} width={size} height={size} viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.7" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true">{paths[name]}</svg>
}

const panel = 'rounded-xl border border-line bg-white shadow-[0_1px_3px_#102a4308]'
const field = 'min-h-11 w-full rounded-lg border border-line bg-white px-3 text-sm text-ink placeholder:text-muted hover:border-muted focus:border-blue'
const desc = 'text-sm leading-relaxed text-muted'
const button = 'inline-flex min-h-11 shrink-0 items-center justify-center gap-2 rounded-lg px-3.5 text-sm font-bold disabled:cursor-not-allowed disabled:border-line disabled:bg-workspace disabled:text-muted'

function Button({ children, onClick, variant = 'secondary', type = 'button', disabled = false }: { children: ReactNode; onClick?: () => void; variant?: 'primary' | 'secondary' | 'danger' | 'text'; type?: 'button' | 'submit'; disabled?: boolean }) {
  const colors = {
    primary: 'border border-blue bg-blue text-white hover:border-darkblue hover:bg-darkblue',
    secondary: 'border border-line bg-white text-ink hover:bg-workspace',
    danger: 'border border-absent bg-absent text-white hover:bg-red-800',
    text: 'text-blue hover:bg-blue/5',
  }
  return <button type={type} onClick={onClick} disabled={disabled} className={`${button} ${colors[variant]}`}>{children}</button>
}

function IconButton({ icon, label, onClick, expanded }: { icon: string; label: string; onClick: () => void; expanded?: boolean }) {
  return <button type="button" aria-label={label} aria-expanded={expanded} title={label} onClick={onClick} className="inline-grid size-11 shrink-0 place-items-center rounded-lg text-muted hover:bg-workspace hover:text-blue"><Icon name={icon} size={18}/></button>
}

function Brand() {
  return <div className="flex items-center gap-3">
    <span className="grid size-10 shrink-0 place-items-center rounded-[10px] bg-blue text-white"><Icon name="logo" size={25}/></span>
    <span className="block text-[23px] leading-none font-bold tracking-[-.5px]">Attendly</span>
  </div>
}

function Badge({ children, tone = 'neutral' }: { children: ReactNode; tone?: string }) {
  const colors: Record<string, string> = {
    green: 'bg-present-tint text-[#166534] [&>i]:bg-present',
    blue: 'bg-[#EAF1FF] text-blue [&>i]:bg-blue',
    red: 'bg-[#FEECEC] text-absent [&>i]:bg-absent',
    orange: 'bg-[#FFF4E3] text-[#92400E] [&>i]:bg-warning',
    neutral: 'bg-workspace text-muted [&>i]:bg-muted',
  }
  return <span className={`inline-flex items-center gap-1.5 whitespace-nowrap rounded-full px-2.5 py-1 text-xs leading-4 font-bold ${colors[tone]}`}><i aria-hidden="true" className="size-1.5 shrink-0 rounded-full"/>{children}</span>
}

const initials = (name: string) => name.trim().split(/\s+/).slice(0, 2).map((part) => part[0]).join('').toUpperCase()
const avatarColors = ['bg-[#EEF2FF] text-darkblue', 'bg-[#E4F6F6] text-[#126468]', 'bg-[#EAF1FF] text-blue', 'bg-[#EEF2F6] text-darkblue']
function Avatar({ name, index = 0, header = false }: { name: string; index?: number; header?: boolean }) {
  return <span aria-hidden="true" className={`grid shrink-0 place-items-center rounded-full font-bold ${header ? 'size-9 text-sm' : 'size-8 text-xs'} ${avatarColors[index % avatarColors.length]}`}>{initials(name)}</span>
}

const nav = ['Overview', 'Students', 'Teachers', 'Courses', 'Sessions', 'Attendance', 'Reports'] as const
type Section = typeof nav[number]
type Page = Section | 'Style Guide'
type Entity = 'Students' | 'Teachers' | 'Courses' | 'Sessions'
type Row = Record<string, string>
type Marks = Record<string, Record<string, string>>
type Records = Record<Entity, Row[]>
type Dialog = { entity: Entity; mode: 'add' | 'edit' | 'view' | 'delete'; row?: Row } | { mode: 'example' }
type Option = string | [string, string]
type Col = string | { label: string; align: 'right' }

const departments = ['Computer Science', 'Engineering', 'Business', 'Mathematics']
const clock = new Intl.DateTimeFormat('en-US', { weekday: 'short', month: 'short', day: 'numeric', year: 'numeric' })
const dateShort = new Intl.DateTimeFormat('en-US', { month: 'short', day: 'numeric', year: 'numeric' })
const dayKey = (date: Date) => `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`
const formatDate = (key?: string) => key ? dateShort.format(new Date(`${key}T12:00:00`)) : '—'
const currentDate = new Date()
const sinceMonday = (currentDate.getDay() + 6) % 7
const relativeDate = (offset: number, base = new Date()) => {
  const date = new Date(base)
  date.setDate(date.getDate() + offset)
  return dayKey(date)
}
const person = (id: string, name: string, dept: string, idx: number): Row => ({ id, name, dept, email: `${name.toLowerCase().replaceAll(' ', '.')}@example.edu`, phone: `555-01${String(idx % 100).padStart(2, '0')}`, year: String(currentDate.getFullYear() - idx % 4), username: name.toLowerCase().replaceAll(' ', '.') })
const teacherNames = ['Dr. Sarah Mitchell', 'Prof. James Carter', 'Dr. Emily Chen', 'Prof. Daniel Brooks', 'Dr. Priya Patel', 'Prof. Marcus Reed']
const courseList = [
  ['CS101', 'Introduction to Computing'], ['MATH201', 'Linear Algebra'], ['BUS110', 'Principles of Management'],
  ['ENG204', 'Engineering Mechanics'], ['CS220', 'Data Structures'], ['MATH210', 'Discrete Mathematics'],
  ['BUS230', 'Marketing Fundamentals'], ['ENG230', 'Materials Science'], ['CS310', 'Database Systems'],
  ['MATH305', 'Applied Statistics'], ['BUS310', 'Business Analytics'], ['ENG310', 'Systems Engineering'],
]

function seed(): { records: Records; marks: Marks } {
  const Teachers = teacherNames.map((name, i) => person(`TCH-${101 + i}`, name, departments[[0, 3, 2, 1, 0, 1][i]], i))
  const Courses = courseList.map(([id, name], i) => ({ id, name, teachers: Teachers[i % Teachers.length].id, credits: i % 4 === 3 ? '4' : '3', description: `Core undergraduate course in ${name.toLowerCase()}.` }))
  const firstNames = ['Amelia', 'Noah', 'Olivia', 'Liam', 'Ava', 'Elijah', 'Mia', 'Lucas', 'Isabella', 'Ethan', 'Sofia', 'Leo', 'Hannah', 'Zoe', 'Aiden', 'Nora']
  const lastNames = ['Johnson', 'Williams', 'Martinez', 'Anderson', 'Taylor', 'Thomas', 'Moore', 'Jackson']
  const firstFour = ['Emma Wilson', 'Liam Anderson', 'Olivia Brown', 'Noah Davis']
  const Students: Row[] = Array.from({ length: 128 }, (_, i) => ({
    ...person(`STU-${String(i + 1).padStart(3, '0')}`, firstFour[i] || `${firstNames[i % 16]} ${lastNames[Math.floor(i / 16)]}`, departments[[0, 3, 2, 1][i % 4]], i),
    course: Courses[i % Courses.length].id,
  }))
  const marks: Marks = {}
  const schedule = (i: number, seq: number, date: string, open: boolean): Row => ({
    id: `SES-${String(seq + 1).padStart(3, '0')}`, course: Courses[i].id, teacher: Courses[i].teachers, date,
    start: `${String(9 + seq % 6).padStart(2, '0')}:00`, end: `${String(10 + seq % 6).padStart(2, '0')}:00`, status: open ? 'Open' : 'Closed',
  })
  const Sessions = Array.from({ length: 8 }, (_, i) => schedule(i, i, relativeDate(-Math.min(Math.floor(i / 2), sinceMonday)), i === 1 || i === 4))
  Courses.forEach((course, i) => {
    for (let j = 0; j < 8; j++) {
      const session = schedule(i, Sessions.length, relativeDate(-7 * (j + 1) - i % 3), false)
      Sessions.push(session)
    }
    Sessions.filter((s) => s.course === course.id && s.status === 'Closed').forEach((session, j) => {
      marks[session.id] = Object.fromEntries(Students.filter((student) => student.course === course.id).map((student) => {
        const index = Students.indexOf(student)
        return [student.id, (index < 4 ? j < [4, 3, 3, 3][index] : (index + j) % 12 === 0) ? 'Absent' : 'Present']
      }))
    })
  })
  return { records: { Students, Teachers, Courses, Sessions }, marks }
}

function Select({ label, value, onChange, options, all, required = false }: { label: string; value: string; onChange: (value: string) => void; options: Option[]; all?: string; required?: boolean }) {
  return <label className="grid min-w-0 gap-1.5 font-bold">
    {label}
    <span className="relative block min-w-0 font-normal">
      <select className={`${field} appearance-none pr-9`} value={value} onChange={(e) => onChange(e.target.value)} required={required}>
        {all && <option value="">{all}</option>}
        {options.map((option) => {
          const [key, text] = typeof option === 'string' ? [option, option] : option
          return <option key={key} value={key}>{text}</option>
        })}
      </select>
      <Icon name="down" size={16} className="pointer-events-none absolute top-3.5 right-3 text-muted"/>
    </span>
  </label>
}

function Search({ value, onChange, placeholder }: { value: string; onChange: (value: string) => void; placeholder: string }) {
  return <label className="grid min-w-0 gap-1.5 font-bold">Search
    <span className="relative block font-normal"><Icon name="search" size={17} className="pointer-events-none absolute top-3.5 left-3 text-muted"/>
      <input type="search" className={`${field} pl-9`} value={value} onChange={(e) => onChange(e.target.value)} placeholder={placeholder}/>
    </span>
  </label>
}

function Table({ columns, rows, label, empty = 'No records match the current selection.' }: { columns: Col[]; rows: ReactNode[][]; label: string; empty?: string }) {
  return <table aria-label={label} className="w-full border-collapse text-left text-[13px]">
    <thead className="border-y border-line bg-workspace text-muted"><tr>{columns.map((c) => {
      const name = typeof c === 'string' ? c : c.label
      return <th scope="col" key={name} className={`px-3 py-2.5 font-bold first:pl-4 last:pr-4 ${typeof c === 'string' ? '' : 'text-right'}`}>{name}</th>
    })}</tr></thead>
    <tbody className="divide-y divide-line">{rows.length ? rows.map((row, i) => <tr key={i} className="hover:bg-workspace/60">
      {row.map((cell, j) => <td key={j} className={`h-[47px] px-3 py-1.5 break-words first:pl-4 last:pr-4 ${typeof columns[j] === 'string' ? '' : 'text-right'}`}>{cell}</td>)}
    </tr>) : <tr><td colSpan={columns.length} className="px-4 py-12 text-center"><div className="mx-auto mb-3 grid size-10 place-items-center rounded-lg bg-workspace text-muted"><Icon name="inbox"/></div><p className="text-sm font-bold">No records to display</p><p className={desc}>{empty}</p></td></tr>}</tbody>
  </table>
}

function PagedTable({ columns, rows, label, empty }: { columns: Col[]; rows: ReactNode[][]; label: string; empty?: string }) {
  const [requested, setPage] = useState(1)
  const size = 8
  const count = Math.max(1, Math.ceil(rows.length / size))
  const page = Math.min(requested, count)
  return <>
    <div className="max-[850px]:overflow-x-auto"><Table columns={columns} rows={rows.slice((page - 1) * size, page * size)} label={label} empty={empty}/></div>
    <div className="flex flex-wrap items-center justify-between gap-2 border-t border-line px-4 py-1.5">
      <span className={desc}>{rows.length ? `Showing ${(page - 1) * size + 1}–${Math.min(page * size, rows.length)} of ${rows.length}` : '0 records'}</span>
      {count > 1 && <div className="flex items-center gap-1">
        <Button disabled={page === 1} onClick={() => setPage(page - 1)}><Icon name="left" size={15}/> Previous</Button>
        <span className="px-2 text-muted">{page} / {count}</span>
        <Button disabled={page === count} onClick={() => setPage(page + 1)}>Next <Icon name="right" size={15}/></Button>
      </div>}
    </div>
  </>
}

const iconTints: Record<string, string> = { blue: 'bg-[#EAF1FF] text-blue', teal: 'bg-[#E4F6F6] text-[#126468]', dark: 'bg-[#EEF2FF] text-darkblue', green: 'bg-present-tint text-[#166534]', orange: 'bg-[#FFF4E3] text-[#92400E]' }
type Metric = { label: string; value: ReactNode; icon: string; tone: string }
function Metrics({ items }: { items: Metric[] }) {
  return <div className="grid grid-cols-1 gap-3 min-[520px]:grid-cols-2 min-[1050px]:grid-cols-4 min-[1150px]:gap-4">
    {items.map((item) => <article key={item.label} className={`${panel} flex min-w-0 flex-col items-start px-[18px] py-4`}>
      <span className={`mb-3 grid size-9 place-items-center rounded-[9px] ${iconTints[item.tone]}`}><Icon name={item.icon} size={19}/></span>
      <span className="font-medium text-muted">{item.label}</span>
      <strong className="mt-1 text-[27px] leading-8 font-bold tracking-[-.65px] tabular-nums">{item.value}</strong>
    </article>)}
  </div>
}

function PageHeading({ title, subtitle, action }: { title: string; subtitle: string; action?: ReactNode }) {
  return <div className="flex flex-wrap items-center justify-between gap-3">
    <div><h1 className="text-[26px] leading-8 font-bold tracking-[-.45px]">{title}</h1><p className={`mt-1 ${desc}`}>{subtitle}</p></div>{action}
  </div>
}

function DemoNote() {
  return <p className="flex items-center gap-2 text-sm text-muted"><Icon name="info" size={15}/> Sample data for demonstration only.</p>
}

function reportRows(records: Records, marks: Marks, students: Row[], course = '') {
  const sessions = records.Sessions.filter((session) => session.status === 'Closed' && (!course || session.course === course))
  return students.map((student) => {
    const completed = sessions.filter((session) => student.course === session.course)
    const absences = completed.filter((session) => marks[session.id]?.[student.id] === 'Absent').length
    const present = completed.filter((session) => marks[session.id]?.[student.id] === 'Present').length
    const rate = completed.length ? absences / completed.length * 100 : 0
    return { student, completed, absences, present, rate }
  })
}
const percent = (n: number) => `${n.toFixed(1)}%`
function attendanceRate(report: ReturnType<typeof reportRows>) {
  const present = report.reduce((total, row) => total + row.present, 0)
  const absent = report.reduce((total, row) => total + row.absences, 0)
  return present + absent ? percent(present / (present + absent) * 100) : '—'
}

function Overview({ records, marks, go, create }: { records: Records; marks: Marks; go: (page: Page) => void; create: () => void }) {
  const report = reportRows(records, marks, records.Students)
  const ranked = report.filter((r) => r.rate > 25).sort((a, b) => b.rate - a.rate)
  const recent = [...records.Sessions].sort((a, b) => b.date.localeCompare(a.date)).slice(0, 5)
  const today = new Date()
  const sinceStart = (today.getDay() + 6) % 7
  const week = records.Sessions.filter((s) => s.date >= relativeDate(-sinceStart, today) && s.date <= relativeDate(6 - sinceStart, today)).length
  return <>
    <PageHeading title="Overview" subtitle="Here’s what’s happening with attendance across your institution." action={<Button variant="primary" onClick={create}><Icon name="plus" size={18}/> Create Session</Button>}/>
    <Metrics items={[
      { label: 'Total Students', value: records.Students.length.toLocaleString(), icon: 'students', tone: 'blue' },
      { label: 'Active Courses', value: records.Courses.length.toLocaleString(), icon: 'courses', tone: 'teal' },
      { label: 'Sessions This Week', value: week, icon: 'sessions', tone: 'dark' },
      { label: 'Attendance Rate', value: attendanceRate(report), icon: 'attendance', tone: 'green' },
    ]}/>
    <div className="grid items-stretch gap-4 min-[1030px]:grid-cols-[1.43fr_1fr]">
      <section className={`${panel} flex min-w-0 flex-col`}>
        <div className="flex items-start gap-3 px-4 py-3.5">
          <span className="grid size-9 shrink-0 place-items-center rounded-lg bg-[#EAF1FF] text-blue"><Icon name="sessions" size={19}/></span>
          <div><h2 className="text-lg leading-6 font-bold">Recent Sessions</h2><p className={desc}>Latest class sessions across all courses.</p></div>
        </div>
        <Table label="Recent Sessions" columns={['Course', 'Teacher', 'Date', 'Status']} rows={recent.map((r) => [
          <div className="leading-4"><div className="font-bold">{r.course}</div><div className="mt-0.5 text-muted">{records.Courses.find((c) => c.id === r.course)?.name || 'Unassigned'}</div></div>,
          records.Teachers.find((t) => t.id === r.teacher)?.name || 'Unassigned',
          <span className="text-muted">{formatDate(r.date)}</span>,
          <Badge tone={r.status === 'Closed' ? 'green' : 'blue'}>{r.status === 'Closed' ? 'Completed' : 'Open'}</Badge>,
        ])}/>
        <div className="mt-auto border-t border-line px-2.5 py-0.5"><Button variant="text" onClick={() => go('Sessions')}>View all sessions <Icon name="arrow" size={16}/></Button></div>
      </section>
      <section className={`${panel} flex min-w-0 flex-col`}>
        <div className="flex items-start gap-3 px-4 py-3.5">
          <span className="grid size-9 shrink-0 place-items-center rounded-lg bg-[#FFF4E3] text-[#92400E]"><Icon name="warning" size={19}/></span>
          <div><h2 className="text-lg leading-6 font-bold">Students at Risk</h2><p className={desc}>Students above the 25% absence limit.</p></div>
        </div>
        <Table label="Students at Risk" empty="No students are above the absence limit." columns={['Student', 'Department', { label: 'Absence %', align: 'right' }]} rows={ranked.slice(0, 5).map(({ student, rate }, i) => [
          <div className="flex items-center gap-2.5"><Avatar name={student.name} index={i}/><div className="leading-4 font-bold">{student.name}<div className="mt-0.5 font-normal text-muted">{student.id}</div></div></div>,
          <span className="text-muted">{student.dept}</span>,
          <Badge tone="red">{percent(rate)}</Badge>,
        ])}/>
        <div className="mt-auto border-t border-line px-2.5 py-0.5"><Button variant="text" onClick={() => go('Reports')}>View Report <Icon name="arrow" size={16}/></Button></div>
      </section>
    </div>
    <DemoNote/>
  </>
}

const entityMeta = {
  Students: { title: 'Students Management', subtitle: 'Manage and organize student information.', action: 'Add Student', single: 'Student', search: 'Search by name or student ID...' },
  Teachers: { title: 'Teachers Management', subtitle: 'Manage teacher information and course assignments.', action: 'Add Teacher', single: 'Teacher', search: 'Search by teacher name or ID...' },
  Courses: { title: 'Courses Management', subtitle: 'Organize courses and their academic assignments.', action: 'Add Course', single: 'Course', search: 'Search by course name or code...' },
  Sessions: { title: 'Sessions Management', subtitle: 'Create and manage class sessions for each course.', action: 'Create Session', single: 'Session', search: '' },
}
const match = (values: string[], query: string) => values.join(' ').toLowerCase().includes(query.trim().toLowerCase())
const idToName = (rows: Row[], id: string) => rows.find((row) => row.id === id)?.name
const listOptions = (rows: Row[]): Option[] => rows.map((r) => [r.id, r.name])
const statusBadge = (status: string) => <Badge tone={status === 'Open' ? 'blue' : 'green'}>{status}</Badge>

function ActionList({ entity, row, open, toggle, attendance }: { entity: Entity; row: Row; open: (dialog: Dialog) => void; toggle: () => void; attendance: () => void }) {
  const root = useRef<HTMLDivElement>(null)
  const [expanded, setExpanded] = useState(false)
  useEffect(() => {
    if (!expanded) return
    function outside(e: PointerEvent) { if (!root.current?.contains(e.target as Node)) setExpanded(false) }
    document.addEventListener('pointerdown', outside)
    root.current?.querySelector<HTMLButtonElement>('[data-option]')?.focus()
    return () => document.removeEventListener('pointerdown', outside)
  }, [expanded])
  const options: [string, () => void][] = [['View', () => open({ entity, row, mode: 'view' })], ['Edit', () => open({ entity, row, mode: 'edit' })]]
  if (entity === 'Sessions') options.push(['Take attendance', attendance], [row.status === 'Open' ? 'Close session' : 'Open session', toggle])
  options.push(['Delete', () => open({ entity, row, mode: 'delete' })])
  return <div ref={root} className="relative inline-block" onKeyDown={(e) => {
    if (e.key === 'Escape' && expanded) {
      e.stopPropagation()
      setExpanded(false)
      root.current?.querySelector('button')?.focus()
    }
  }} onBlur={(e) => { if (!e.currentTarget.contains(e.relatedTarget)) setExpanded(false) }}>
    <IconButton icon="more" label={`Actions for ${row.name || row.id}`} onClick={() => setExpanded(!expanded)} expanded={expanded}/>
    {expanded && <div className={`${panel} absolute top-10 right-0 z-20 grid min-w-40 p-1 shadow-lg`}>
      {options.map(([label, action]) => <button type="button" data-option key={label} className={`min-h-11 rounded-md px-3 text-left text-sm hover:bg-workspace ${label === 'Delete' ? 'text-absent' : ''}`} onClick={() => { setExpanded(false); root.current?.querySelector('button')?.focus(); action() }}>{label}</button>)}
    </div>}
  </div>
}

function Management({ entity, records, open, toggle, attendance }: { entity: Entity; records: Records; open: (dialog: Dialog) => void; toggle: (row: Row) => void; attendance: (row: Row) => void }) {
  const [filters, set] = useState<Row>({})
  const filter = (key: string) => ({ value: filters[key] || '', onChange: (value: string) => set((prev) => ({ ...prev, [key]: value })) })
  const meta = entityMeta[entity]
  const rows = records[entity].filter((row) =>
    (!filters.q || match([row.name || '', row.id], filters.q)) &&
    (!filters.dept || row.dept === filters.dept) && (!filters.year || row.year === filters.year) &&
    (!filters.teacher || row.teacher === filters.teacher || row.teachers?.split(',').includes(filters.teacher)) &&
    (!filters.course || row.course === filters.course) && (!filters.date || row.date === filters.date) &&
    (!filters.status || row.status === filters.status),
  )
  const columns = entity === 'Students' ? ['Student ID', 'Name', 'Department', 'Email', 'Phone', 'Enrollment Year', 'Actions']
    : entity === 'Teachers' ? ['Teacher ID', 'Teacher Name', 'Department', 'Email', 'Phone', 'Actions']
    : entity === 'Courses' ? ['Course Code', 'Course Name', 'Credit Hours', 'Assigned Teachers', 'Students', 'Actions']
    : ['Session ID', 'Course', 'Teacher', 'Date', 'Start Time', 'End Time', 'Status', 'Actions']
  const tableRows = rows.map((row) => {
    const name = <strong>{row.name}</strong>
    const values = entity === 'Students' ? [name, row.dept, row.email, row.phone, row.year] :
      entity === 'Teachers' ? [name, row.dept, row.email, row.phone] :
      entity === 'Courses' ? [name, row.credits, row.teachers?.split(',').map((id) => idToName(records.Teachers, id)).filter(Boolean).join(', ') || 'Unassigned', records.Students.filter((s) => s.course === row.id).length] :
      [<div><strong>{row.course}</strong><div className="text-muted">{idToName(records.Courses, row.course)}</div></div>, idToName(records.Teachers, row.teacher) || 'Unassigned', formatDate(row.date), row.start, row.end, statusBadge(row.status)]
    return [<span className="whitespace-nowrap text-muted">{row.id}</span>, ...values, <ActionList entity={entity} row={row} open={open} toggle={() => toggle(row)} attendance={() => attendance(row)}/>]
  })
  return <>
    <PageHeading title={meta.title} subtitle={meta.subtitle} action={<Button variant="primary" onClick={() => open({ entity, mode: 'add' })}><Icon name="plus" size={18}/>{meta.action}</Button>}/>
    {entity === 'Courses' && <Metrics items={[
      { label: 'Total Courses', value: records.Courses.length, icon: 'courses', tone: 'blue' },
      { label: 'Assigned Teachers', value: new Set(records.Courses.flatMap((c) => (c.teachers || '').split(',')).filter(Boolean)).size, icon: 'teachers', tone: 'teal' },
      { label: 'Enrolled Students', value: records.Students.filter((s) => s.course).length, icon: 'students', tone: 'dark' },
    ]}/>}
    <section className={panel} aria-label={`${entity} directory`}>
      <div className="grid gap-3 p-4 min-[700px]:grid-cols-[repeat(auto-fit,minmax(145px,1fr))]">
        {meta.search && <Search {...filter('q')} placeholder={meta.search}/>}
        {(entity === 'Students' || entity === 'Teachers') && <Select label="Department" all="All departments" options={departments} {...filter('dept')}/>}
        {entity === 'Students' && <Select label="Enrollment Year" all="All years" options={[...new Set(records.Students.map((r) => r.year))].sort().reverse()} {...filter('year')}/>}
        {entity === 'Sessions' && <Select label="Course" all="All courses" options={listOptions(records.Courses)} {...filter('course')}/>}
        {(entity === 'Courses' || entity === 'Sessions') && <Select label="Teacher" all="All teachers" options={listOptions(records.Teachers)} {...filter('teacher')}/>}
        {entity === 'Sessions' && <><label className="grid gap-1.5 font-bold">Date<input className={`${field} font-normal`} type="date" {...{ value: filter('date').value, onChange: (e) => filter('date').onChange(e.target.value) }}/></label><Select label="Status" all="All statuses" options={['Open', 'Closed']} {...filter('status')}/></>}
      </div>
      <PagedTable key={JSON.stringify(filters)} label={entity} columns={columns} rows={tableRows}/>
    </section>
    <DemoNote/>
  </>
}

function AttendanceEditor({ records, marks, initial, save }: { records: Records; marks: Marks; initial: string; save: (id: string, entries: Row) => void }) {
  const start = records.Sessions.find((s) => s.id === initial) || records.Sessions.find((s) => s.status === 'Open') || records.Sessions[0]
  const [course, setCourse] = useState(start?.course || records.Courses[0]?.id || '')
  const list = records.Sessions.filter((s) => s.course === course)
  const [sessionId, setSessionId] = useState(start?.id || '')
  const session = list.find((s) => s.id === sessionId) || list[0]
  const students = records.Students.filter((s) => s.course === course)
  const [draft, setDraft] = useState<Row>(marks[start?.id] || {})
  const [notice, setNotice] = useState('')
  const [error, setError] = useState(false)
  function select(id: string) { setSessionId(id); setDraft(marks[id] || {}); setNotice('') }
  const changed = students.some((s) => (draft[s.id] || '') !== (marks[session?.id]?.[s.id] || ''))
  return <>
    <PageHeading title="Attendance Management" subtitle="Record and review student attendance for a selected session."/>
    <section className={`${panel} grid gap-4 p-4 min-[740px]:grid-cols-3`} aria-label="Session selection">
      <Select label="Course" value={course} options={listOptions(records.Courses)} all={!records.Courses.length ? 'No courses' : undefined} onChange={(id) => { setCourse(id); select(records.Sessions.find((s) => s.course === id)?.id || '') }}/>
      <Select label="Session" value={session?.id || ''} options={list.map((s) => [s.id, `${s.id} · ${formatDate(s.date)} · ${s.status}`])} all={!list.length ? 'No sessions' : undefined} onChange={select}/>
      <div className="grid gap-1.5 font-bold">Session Date<span className={`${field} flex items-center gap-2 font-normal`}><Icon name="sessions" size={17} className="text-muted"/>{formatDate(session?.date)}</span></div>
    </section>
    <section className={panel}>
      <div className="flex flex-wrap items-center justify-between gap-3 p-4"><div><h2 className="text-lg font-bold">Session Attendance</h2><p className={desc}>One record per student and session. Saving replaces earlier marks.</p></div>
      <Button disabled={!session || !students.length} onClick={() => { setDraft(Object.fromEntries(students.map((s) => [s.id, 'Present']))); setNotice('') }}><Icon name="check" size={17}/> Mark All Present</Button></div>
      <Table columns={['Student ID', 'Student Name', 'Department', 'Attendance Status']} label="Attendance roster" empty={!session ? 'Select a course with a scheduled session.' : 'No students are enrolled in this course.'} rows={session ? students.map((s) => [
        s.id, <strong>{s.name}</strong>, s.dept,
        <select aria-label={`Attendance for ${s.name}`} className={`${field} max-w-40 ${draft[s.id] === 'Present' ? 'bg-present-tint text-[#166534]' : draft[s.id] === 'Absent' ? 'bg-[#FEECEC] text-absent' : ''}`} value={draft[s.id] || ''} onChange={(e) => { setDraft({ ...draft, [s.id]: e.target.value }); setNotice('') }}><option value="">Not marked</option><option>Present</option><option>Absent</option></select>,
      ]) : []}/>
      <div className="flex flex-wrap items-center justify-between gap-3 border-t border-line p-4">
        <p role="status" className={notice ? (error ? 'text-absent' : 'text-[#166534]') : desc}>{notice || (changed ? 'Unsaved changes' : 'No unsaved changes')}</p>
        <div className="flex flex-wrap gap-2"><Button disabled={!changed} onClick={() => select(session.id)}>Reset Changes</Button><Button variant="primary" disabled={!changed} onClick={() => {
          if (students.some((s) => !draft[s.id])) { setError(true); setNotice('Mark each student Present or Absent before saving.'); return }
          save(session.id, Object.fromEntries(students.map((s) => [s.id, draft[s.id]]))); setError(false); setNotice('Attendance saved successfully.')
        }}>Save Attendance</Button></div>
      </div>
    </section>
    <DemoNote/>
  </>
}

function Reports({ records, marks }: { records: Records; marks: Marks }) {
  const [course, setCourse] = useState('')
  const [dept, setDept] = useState('')
  const [query, setQuery] = useState('')
  const students = records.Students.filter((s) => (!dept || s.dept === dept) && (!course || s.course === course) && match([s.id, s.name], query))
  const report = reportRows(records, marks, students, course).sort((a, b) => b.rate - a.rate)
  return <>
    <PageHeading title="Attendance Reports" subtitle="Review attendance rates and identify students with high absence levels."/>
    <section className={`${panel} grid gap-3 p-4 min-[760px]:grid-cols-3`} aria-label="Report filters">
      <Select label="Course" all="All courses" options={listOptions(records.Courses)} value={course} onChange={setCourse}/>
      <Select label="Department" all="All departments" options={departments} value={dept} onChange={setDept}/>
      <Search value={query} onChange={setQuery} placeholder="Search by name or student ID..."/>
    </section>
    <Metrics items={[
      { label: 'Total Students', value: report.length, icon: 'students', tone: 'blue' },
      { label: 'Total Completed Sessions', value: new Set(report.flatMap((r) => r.completed.map((s) => s.id))).size, icon: 'sessions', tone: 'dark' },
      { label: 'Students Above Absence Limit', value: report.filter((r) => r.rate > 25).length, icon: 'warning', tone: 'orange' },
      { label: 'Average Attendance Rate', value: attendanceRate(report), icon: 'attendance', tone: 'green' },
    ]}/>
    <section className={panel}>
      <div className="p-4"><h2 className="text-lg font-bold">Student Attendance Summary</h2><p className={desc}>Absence % is recorded absences divided by completed sessions. The average attendance rate uses recorded marks only.</p></div>
      <PagedTable key={`${course}/${dept}/${query}`} label="Attendance report" columns={['Student ID', 'Student Name', 'Total Sessions', 'Absences', 'Absence %', 'Status']} rows={report.map(({ student, completed, absences, rate }) => [
        student.id, <strong>{student.name}</strong>, completed.length, absences, completed.length ? <span className={rate > 25 ? 'font-bold text-absent' : ''}>{percent(rate)}</span> : '—',
        <Badge tone={rate > 25 ? 'orange' : 'neutral'}>{!completed.length ? 'No sessions' : rate > 25 ? 'Above limit' : 'Normal'}</Badge>,
      ])}/>
    </section><DemoNote/>
  </>
}

function Modal({ title, onClose, children }: { title: string; onClose: () => void; children: ReactNode }) {
  const ref = useRef<HTMLDialogElement>(null)
  useEffect(() => { const el = ref.current; el?.showModal(); return () => el?.close() }, [])
  return <dialog ref={ref} aria-labelledby="dialog-title" onCancel={(e) => { e.preventDefault(); onClose() }} className={`${panel} fixed inset-0 m-auto max-h-[calc(100dvh-32px)] w-[calc(100%-32px)] max-w-[560px] overflow-auto p-0 text-ink backdrop:bg-navy/45`}>
    <div className="flex items-center justify-between gap-3 border-b border-line py-2 pr-2 pl-5"><h2 id="dialog-title" className="text-lg font-bold">{title}</h2><IconButton icon="close" label="Close dialog" onClick={onClose}/></div>
    {children}
  </dialog>
}

function RecordDialog({ dialog, records, close, save, remove }: { dialog: Dialog; records: Records; close: () => void; save: (entity: Entity, row: Row, old?: Row) => void; remove: (entity: Entity, row: Row) => void }) {
  const [form, setForm] = useState<Row>(dialog.mode === 'example' ? {} : dialog.row || (dialog.entity === 'Sessions' ? { date: dayKey(new Date()), start: '09:00', end: '10:00' } : {}))
  const [error, setError] = useState('')
  if (dialog.mode === 'example') return <Modal title="Confirmation example" onClose={close}><p className="p-5">Delete this sample record? This preview won’t change your demo data.</p><div className="flex justify-end gap-2 border-t border-line p-4"><Button onClick={close}>Cancel</Button><Button variant="danger" onClick={close}>Delete</Button></div></Modal>
  const { entity, mode, row } = dialog
  const { single } = entityMeta[entity]
  const isPerson = entity === 'Students' || entity === 'Teachers'
  const update = (key: string, value: string) => { setForm((prev) => ({ ...prev, [key]: value, ...(entity === 'Sessions' && key === 'course' ? { teacher: '' } : {}) })); setError('') }
  const input = (key: string, label: string, type = 'text', required = true) => <label className="grid min-w-0 gap-1.5 font-bold">{label}<input type={type} required={required} value={form[key] || ''} onChange={(e) => update(key, e.target.value)} className={`${field} font-normal`} {...(key === 'year' ? { min: 1900, max: currentDate.getFullYear() + 1 } : key === 'credits' ? { min: 1, max: 30 } : {})}/></label>
  const dropdown = (key: string, label: string, options: Option[], all: string, required = true) => <Select {...{ label, options, all, required }} value={form[key] || ''} onChange={(v) => update(key, v)}/>
  function submit(e: FormEvent) {
    e.preventDefault()
    const clean = Object.fromEntries(Object.entries(form).map(([k, v]) => [k, v.trim()]))
    if (entity !== 'Sessions' && !clean.name) { setError('Enter a name.'); return }
    if (isPerson && (!clean.username || (mode === 'add' && !clean.password))) { setError('Enter a username and password for new records.'); return }
    if (entity === 'Sessions' && clean.end <= clean.start) { setError('End time must be after start time.'); return }
    if (entity === 'Courses' && !clean.id) { setError('Enter a course code.'); return }
    if (isPerson && [...records.Students, ...records.Teachers].some((r) => r !== row && r.username?.toLowerCase() === clean.username.toLowerCase())) { setError('This username is already in use.'); return }
    if (entity === 'Courses' && records.Courses.some((r) => r !== row && r.id.toUpperCase() === clean.id.toUpperCase())) { setError('This course code is already in use.'); return }
    delete clean.password
    const prefix = { Students: 'STU', Teachers: 'TCH', Sessions: 'SES', Courses: '' }[entity]
    const next = Math.max(0, ...records[entity].map((r) => Number(r.id.split('-').at(-1)) || 0)) + 1
    save(entity, { ...clean, id: entity === 'Courses' ? clean.id.toUpperCase() : row?.id || `${prefix}-${String(next).padStart(3, '0')}`, ...(entity === 'Sessions' ? { status: row?.status || 'Open' } : {}) }, row)
  }
  const names: Row = { id: entity === 'Courses' ? 'Course Code' : `${single} ID`, name: `${single} Name`, dept: 'Department', email: 'Email', phone: 'Phone Number', year: 'Enrollment Year', username: 'Username', course: 'Course', description: 'Description', credits: 'Credit Hours', teachers: 'Assigned Teachers', teacher: 'Teacher', date: 'Session Date', start: 'Start Time', end: 'End Time', status: 'Status' }
  return <Modal title={`${mode === 'add' ? entityMeta[entity].action : `${mode[0].toUpperCase()}${mode.slice(1)} ${single}`}`} onClose={close}>
    {mode === 'view' && row ? <><dl className="grid grid-cols-2 gap-4 p-5">{Object.entries(row).filter(([key]) => names[key] && (entity !== 'Teachers' || key !== 'year')).map(([key, value]) => <div key={key}><dt className="font-bold">{names[key]}</dt><dd className={`${desc} break-words`}>{(key === 'course' ? idToName(records.Courses, value) : key === 'teacher' ? idToName(records.Teachers, value) : key === 'teachers' ? value.split(',').map((id) => idToName(records.Teachers, id)).filter(Boolean).join(', ') : key === 'date' ? formatDate(value) : value) || '—'}</dd></div>)}</dl><div className="flex justify-end border-t border-line p-4"><Button onClick={close}>Close</Button></div></> :
    mode === 'delete' && row ? <><div className="p-5"><p>Delete <strong>{row.name || row.id}</strong>? This action can’t be undone.</p><p className={`mt-2 ${desc}`}>{entity === 'Courses' ? 'Related sessions and attendance will be removed, and students will be unenrolled.' : entity === 'Students' || entity === 'Sessions' ? 'Related attendance records will also be removed.' : 'Related course and session assignments will be cleared.'}</p></div><div className="flex justify-end gap-2 border-t border-line p-4"><Button onClick={close}>Cancel</Button><Button variant="danger" onClick={() => remove(entity, row)}>Delete {single}</Button></div></> :
    <form onSubmit={submit}>
      <div className="grid gap-4 p-5 min-[470px]:grid-cols-2">
        {isPerson && <>{input('name', `${single} Name`)}{input('email', 'Email', 'email')}{input('phone', 'Phone Number', 'tel')}{dropdown('dept', 'Department', departments, 'Select department')}{entity === 'Students' && <>{input('year', 'Enrollment Year', 'number')}{dropdown('course', 'Enrolled Course', listOptions(records.Courses), 'Not enrolled', false)}</>}{input('username', 'Username')}{input('password', mode === 'edit' ? 'Password (optional)' : 'Password', 'password', mode === 'add')}</>}
        {entity === 'Courses' && <>{input('id', 'Course Code')}{input('name', 'Course Name')}{input('credits', 'Credit Hours', 'number')}
          <label className="col-span-full grid gap-1.5 font-bold">Description<textarea rows={3} className={`${field} py-2 font-normal`} value={form.description || ''} onChange={(e) => update('description', e.target.value)}/></label>
          <fieldset className="col-span-full rounded-lg border border-line px-3 pb-1"><legend className="px-1 font-bold">Assigned Teachers</legend><div className="grid min-[470px]:grid-cols-2">{records.Teachers.map((t) => <label key={t.id} className="flex min-h-11 items-center gap-2"><input type="checkbox" checked={(form.teachers || '').split(',').includes(t.id)} onChange={(e) => update('teachers', e.target.checked ? [form.teachers, t.id].filter(Boolean).join(',') : form.teachers.split(',').filter((id) => id !== t.id).join(','))}/>{t.name}</label>)}</div></fieldset>
        </>}
        {entity === 'Sessions' && <>{dropdown('course', 'Select Course', listOptions(records.Courses), 'Choose course')}{dropdown('teacher', 'Select Teacher', listOptions(records.Teachers.filter((t) => records.Courses.find((c) => c.id === form.course)?.teachers?.split(',').includes(t.id) || t.id === row?.teacher && form.course === row?.course)), 'Choose assigned teacher')}{input('date', 'Session Date', 'date')}{input('start', 'Start Time', 'time')}{input('end', 'End Time', 'time')}</>}
        {error && <p role="alert" className="col-span-full rounded-lg bg-[#FEECEC] p-3 text-absent">{error}</p>}
      </div>
      <div className="flex justify-end gap-2 border-t border-line p-4"><Button onClick={close}>Cancel</Button><Button variant="primary" type="submit">{entity === 'Sessions' && mode === 'add' ? 'Create Session' : `Save ${single}`}</Button></div>
    </form>}
  </Modal>
}

const palette = [
  ['Deep Navy', '#102A43'], ['Primary Blue / Info', '#2563EB'], ['Dark Blue', '#173B67'], ['Turquoise', '#18A6A6'],
  ['Background', '#F4F7FB'], ['Surface', '#FFFFFF'], ['Primary Text', '#1E293B'], ['Secondary Text / Neutral', '#64748B'],
  ['Border', '#E2E8F0'], ['Present Green', '#16A34A'], ['Present Tint', '#DCFCE7'], ['Absent Red', '#DC2626'], ['Warning Orange', '#D97706'],
]
function StyleGuide({ example }: { example: () => void }) {
  const [value, set] = useState('')
  return <>
    <PageHeading title="Design System" subtitle="Attendly’s visual foundations and reusable desktop components."/>
    <section className={`${panel} space-y-4 p-5`}><div className="flex items-center justify-between gap-3"><Brand/><Badge tone="blue">Desktop · 1366 × 768</Badge></div><p className={desc}>Student Attendance Management System · Minimum desktop window: 1100 × 680</p>
      <h2 className="text-lg font-bold">Color palette</h2><div className="grid grid-cols-[repeat(auto-fit,minmax(135px,1fr))] gap-3">{palette.map(([name, hex]) => <div className="overflow-hidden rounded-lg border border-line" key={name}><div className="h-11 border-b border-line" style={{ backgroundColor: hex }}/><div className="p-2"><strong>{name}</strong><div className="text-muted">{hex}</div></div></div>)}</div>
    </section>
    <div className="grid gap-4 min-[1020px]:grid-cols-2">
      <section className={`${panel} space-y-3 p-5`}><h2 className="text-lg font-bold">Typography and spacing</h2><p className={desc}>Arial / SansSerif · no custom font required</p><p className="text-[26px] font-bold">Page title · 26 px</p><p className="text-lg font-bold">Section title · 18 px</p><p>Body and control labels · 14 px</p><p className="text-[13px]">Table text · 13 px</p><p><Badge>Compact badge · 12 px</Badge></p><div className="flex flex-wrap items-end gap-4">{[8, 16, 24, 32, 40].map((n) => <div key={n} className="text-muted"><div className="mb-1 rounded-sm bg-blue/15" style={{ width: n, height: n }}/>{n} px</div>)}</div></section>
      <section className={`${panel} space-y-3 p-5`}><h2 className="text-lg font-bold">Controls and states</h2><p className={desc}>Hover over controls and use Tab to see the focus treatment.</p><div className="flex flex-wrap gap-2"><Button variant="primary">Primary</Button><Button>Secondary</Button><Button variant="danger" onClick={example}>Confirmation</Button><Button disabled>Disabled</Button></div>
        <Search value={value} onChange={set} placeholder="Try a text input..."/>
        <Select label="Dropdown" all="All departments" options={departments} value={departments.includes(value) ? value : ''} onChange={set}/>
        <label className="grid gap-1.5 font-bold">Validation error<input aria-invalid="true" aria-describedby="sample-error" className={`${field} border-absent font-normal`} defaultValue="invalid-email"/><span id="sample-error" className="font-normal text-absent">Enter a valid email address.</span></label>
      </section>
    </div>
    <section className={panel}><div className="space-y-3 p-5"><h2 className="text-lg font-bold">Badges and table states</h2><div className="flex flex-wrap gap-2"><Badge tone="green">Present</Badge><Badge tone="red">Absent</Badge><Badge tone="blue">Open</Badge><Badge tone="green">Completed</Badge><Badge tone="orange">Above limit</Badge><Badge>Normal</Badge></div></div><Table label="Filled table example" columns={['Session ID', 'Course', 'Status']} rows={[[ 'SES-001', 'Introduction to Computing', <Badge tone="green">Completed</Badge> ]]}/><div className="p-5 font-bold">Empty table</div><Table label="Empty table example" columns={['Session ID', 'Course', 'Status']} rows={[]}/></section>
  </>
}

function Login({ onLogin }: { onLogin: () => void }) {
  const [show, setShow] = useState(false)
  const [error, setError] = useState(false)
  return <main className="grid min-h-dvh place-items-center p-6">
    <div className={`${panel} w-full max-w-[430px] p-8 shadow-[0_12px_48px_#102a4310]`}>
      <div className="mb-7 flex justify-center text-navy"><Brand/></div>
      <h1 className="text-center text-[26px] font-bold">Welcome Back</h1><p className={`mt-1 text-center ${desc}`}>Sign in to manage attendance</p>
      <form className="mt-6 grid gap-4" onSubmit={(e) => {
        e.preventDefault()
        const data = new FormData(e.currentTarget)
        if (String(data.get('username')).trim().toLowerCase() === 'admin' && data.get('password') === 'attendly') onLogin()
        else setError(true)
      }} onChange={() => setError(false)}>
        <label className="grid gap-1.5 font-bold">Username<input autoComplete="username" required name="username" className={`${field} font-normal`} aria-invalid={error}/></label>
        <label className="grid gap-1.5 font-bold">Password<span className="relative"><input autoComplete="current-password" required name="password" className={`${field} pr-12 font-normal`} type={show ? 'text' : 'password'} aria-invalid={error}/><span className="absolute inset-y-0 right-0"><IconButton icon={show ? 'hide' : 'eye'} label={show ? 'Hide password' : 'Show password'} onClick={() => setShow(!show)}/></span></span></label>
        {error && <p role="alert" className="rounded-lg bg-[#FEECEC] p-3 text-absent">Incorrect username or password. Try the demo credentials below.</p>}
        <Button variant="primary" type="submit">Sign In</Button>
      </form>
      <p className={`mt-5 rounded-lg bg-workspace px-3 py-2 text-center ${desc}`}>Demo credentials: <strong>admin</strong> / <strong>attendly</strong></p>
    </div>
  </main>
}

export default function App() {
  const [data, setData] = useState(seed)
  const [page, setPage] = useState<Page>('Overview')
  const [signedIn, setSignedIn] = useState(true)
  const [profile, setProfile] = useState(false)
  const profileRoot = useRef<HTMLDivElement>(null)
  const [activeDialog, setDialog] = useState<Dialog | null>(null)
  const [attendanceId, setAttendanceId] = useState('')
  const [feedback, setFeedback] = useState('')
  const { records, marks } = data
  useEffect(() => { document.title = 'Attendly · Student Attendance Management System' }, [])
  function go(next: Page) { setPage(next); setAttendanceId(''); setFeedback(''); setProfile(false); if (page !== next) window.scrollTo(0, 0) }
  function logout() { setSignedIn(false); setProfile(false); setDialog(null); window.scrollTo(0, 0) }
  function saveRow(entity: Entity, row: Row, old?: Row) {
    setData((prev) => {
      const next = { ...prev.records, [entity]: old ? prev.records[entity].map((r) => r.id === old.id ? row : r) : [row, ...prev.records[entity]] }
      let attendanceMarks = prev.marks
      if (entity === 'Courses' && old && old.id !== row.id) {
        next.Students = next.Students.map((s) => s.course === old.id ? { ...s, course: row.id } : s)
        next.Sessions = next.Sessions.map((s) => s.course === old.id ? { ...s, course: row.id } : s)
      }
      if (entity === 'Sessions' && old && old.course !== row.course) {
        attendanceMarks = { ...attendanceMarks }; delete attendanceMarks[row.id]
      }
      return { records: next, marks: attendanceMarks }
    })
    setDialog(null); setFeedback(`${entityMeta[entity].single} ${old ? 'updated' : 'added'} successfully.`)
  }
  function removeRow(entity: Entity, row: Row) {
    setData((prev) => {
      const next = { ...prev.records, [entity]: prev.records[entity].filter((r) => r.id !== row.id) }
      const nextMarks = { ...prev.marks }
      if (entity === 'Courses') {
        next.Sessions = next.Sessions.filter((s) => { if (s.course !== row.id) return true; delete nextMarks[s.id]; return false })
        next.Students = next.Students.map((s) => s.course === row.id ? { ...s, course: '' } : s)
      }
      if (entity === 'Students') Object.keys(nextMarks).forEach((sid) => { nextMarks[sid] = { ...nextMarks[sid] }; delete nextMarks[sid][row.id] })
      if (entity === 'Sessions') delete nextMarks[row.id]
      if (entity === 'Teachers') {
        next.Courses = next.Courses.map((c) => ({ ...c, teachers: (c.teachers || '').split(',').filter((id) => id !== row.id).join(',') }))
        next.Sessions = next.Sessions.map((s) => s.teacher === row.id ? { ...s, teacher: '' } : s)
      }
      return { records: next, marks: nextMarks }
    })
    setDialog(null); setFeedback(`${entityMeta[entity].single} deleted.`)
  }
  if (!signedIn) return <Login onLogin={() => { go('Overview'); setSignedIn(true) }}/>
  return <div className="flex min-h-dvh">
    <aside className="sticky top-0 flex h-dvh w-[66px] shrink-0 flex-col bg-navy text-white min-[900px]:w-[230px]">
      <div className="px-3 pt-7 min-[900px]:px-5"><div className="max-[899px]:[&_span:last-child]:hidden"><Brand/></div><p className="mt-3 hidden text-sm leading-5 text-[#BACDE0] min-[900px]:block">Student Attendance<br/>Management System</p></div>
      <div className="mx-3 mt-6 border-t border-white/15 pt-4 min-[900px]:mx-4"><p className="mb-2 hidden px-3 text-xs font-bold tracking-[1.45px] text-[#BACDE0] min-[900px]:block">WORKSPACE</p></div>
      <nav aria-label="Main navigation" className="grid min-h-0 gap-1 overflow-auto px-2 min-[900px]:px-3">
        {nav.map((item) => <button aria-label={item} aria-current={item === page ? 'page' : undefined} key={item} type="button" onClick={() => go(item)} className={`flex min-h-11 items-center justify-center gap-3 rounded-lg px-2 text-left font-bold focus-visible:outline-white min-[900px]:justify-start min-[900px]:px-3.5 ${item === page ? 'bg-blue text-white shadow-[0_3px_10px_#0b1d37aa]' : 'text-[#D5E2EE] hover:bg-darkblue hover:text-white'}`}><Icon name={item.toLowerCase()} size={19}/><span className="hidden min-[900px]:inline">{item}</span></button>)}
      </nav>
      <div className="mt-auto px-2 pb-4 min-[900px]:px-3">
        <button aria-label="Design System" aria-current={page === 'Style Guide' ? 'page' : undefined} onClick={() => go('Style Guide')} className={`flex min-h-11 w-full items-center justify-center gap-3 rounded-lg px-2 focus-visible:outline-white min-[900px]:justify-start min-[900px]:px-3.5 ${page === 'Style Guide' ? 'bg-blue text-white' : 'text-[#D5E2EE] hover:bg-darkblue'}`}><Icon name="style" size={19}/><span className="hidden min-[900px]:inline">Design System</span></button>
        <div className="mt-2 border-t border-white/15 pt-2"><button aria-label="Logout" onClick={logout} className="flex min-h-11 w-full items-center justify-center gap-3 rounded-lg px-2 text-[#D5E2EE] hover:bg-darkblue focus-visible:outline-white min-[900px]:justify-start min-[900px]:px-3.5"><Icon name="logout" size={19}/><span className="hidden min-[900px]:inline">Logout</span></button></div>
      </div>
    </aside>
    <div className="min-w-0 flex-1">
      <header className="flex min-h-16 items-center justify-between gap-2 border-b border-line bg-white px-4 min-[900px]:px-7">
        <div aria-label="Breadcrumb" className="flex min-w-0 items-center gap-2"><button aria-label="Home" type="button" onClick={() => go('Overview')} className="inline-flex min-h-11 items-center gap-2 rounded-lg px-1 text-muted hover:text-blue"><Icon name="home" size={16}/><span className="hidden sm:inline">Home</span></button><Icon name="right" size={13} className="text-muted"/><span className="truncate font-bold">{page === 'Style Guide' ? 'Design System' : page}</span></div>
        <div className="flex shrink-0 items-center gap-4">
          <span className="hidden items-center gap-2 text-muted min-[720px]:flex"><Icon name="sessions" size={17}/>{clock.format(new Date())}</span>
          <div className="relative min-[720px]:border-l min-[720px]:border-line min-[720px]:pl-4" ref={profileRoot} onBlur={(e) => { if (!e.currentTarget.contains(e.relatedTarget)) setProfile(false) }} onKeyDown={(e) => { if (e.key === 'Escape') { setProfile(false); profileRoot.current?.querySelector('button')?.focus() } }}>
            <button aria-label="Admin account" aria-expanded={profile} onClick={() => setProfile(!profile)} className="flex min-h-11 items-center gap-2.5 rounded-lg px-1 hover:bg-workspace"><Avatar name="Admin" header/><strong className="hidden md:inline">Admin</strong><Icon name="down" size={15} className="text-muted"/></button>
            {profile && <div className={`${panel} absolute top-full right-0 z-30 mt-1 grid min-w-44 p-1 shadow-lg`}><button className="min-h-11 rounded-lg px-3 text-left hover:bg-workspace" onClick={() => go('Style Guide')}>Design System</button><button className="min-h-11 rounded-lg px-3 text-left hover:bg-workspace" onClick={logout}>Logout</button></div>}
          </div>
        </div>
      </header>
      <main className="mx-auto grid max-w-[1600px] content-start gap-5 px-4 pt-6 pb-6 min-[900px]:px-7">
        {feedback && <p role="status" className="rounded-lg border border-present/25 bg-present-tint px-4 py-3 font-bold text-[#166534]">{feedback}</p>}
        {page === 'Overview' ? <Overview records={records} marks={marks} go={go} create={() => setDialog({ entity: 'Sessions', mode: 'add' })}/> :
          page === 'Attendance' ? <AttendanceEditor records={records} marks={marks} initial={attendanceId} save={(id, entries) => setData((prev) => ({ ...prev, marks: { ...prev.marks, [id]: entries } }))}/> :
          page === 'Reports' ? <Reports records={records} marks={marks}/> :
          page === 'Style Guide' ? <StyleGuide example={() => setDialog({ mode: 'example' })}/> :
          <Management key={page} entity={page} records={records} open={setDialog} toggle={(row) => saveRow('Sessions', { ...row, status: row.status === 'Open' ? 'Closed' : 'Open' }, row)} attendance={(row) => { go('Attendance'); setAttendanceId(row.id) }}/>}
      </main>
    </div>
    {activeDialog && <RecordDialog dialog={activeDialog} records={records} close={() => setDialog(null)} save={saveRow} remove={removeRow}/>}
  </div>
}
