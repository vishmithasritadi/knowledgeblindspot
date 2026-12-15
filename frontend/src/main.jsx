import React, { useEffect, useState } from 'react'
import { createRoot } from 'react-dom/client'
import { BrowserRouter, NavLink, Navigate, Route, Routes, useNavigate, useParams } from 'react-router-dom'
import { login, register, getSubjects, getSubjectAssessments, getAssessment, startAttempt, submitAttempt, getAttempts, getDiagnoses, getRecommendations, getFollowUp } from './api'
import './styles.css'

function saveSession(auth) {
  localStorage.setItem('kb_token', auth.accessToken)
  localStorage.setItem('kb_user', JSON.stringify(auth.user))
}

function getUser() {
  try { return JSON.parse(localStorage.getItem('kb_user')) } catch { return null }
}

function Logo() {
  return <NavLink className="logo" to="/">KB<span>KnowledgeBlindspot</span></NavLink>
}

function Shell({ children }) {
  const user = getUser()
  return <div className="app-shell">
    <aside className="sidebar">
      <Logo />
      <nav>
        <NavLink to="/dashboard">Dashboard</NavLink>
        <NavLink to="/subjects">Subjects</NavLink>
        <NavLink to="/analysis">Knowledge Analysis</NavLink>
        <NavLink to="/recommendations">Recommendations</NavLink>
        <NavLink to="/profile">Profile</NavLink>
      </nav>
      <button className="text-button" onClick={() => { localStorage.clear(); location.href = '/' }}>Sign out</button>
      {user && <div className="signed-user">{user.displayName}<small>{user.email}</small></div>}
    </aside>
    <main>{children}</main>
  </div>
}

function Protected({ children }) {
  return getUser() ? children : <Navigate to="/login" replace />
}

function Landing() {
  return <>
    <header className="topbar"><Logo /><nav><a href="#how">How it works</a><a href="#features">Features</a></nav><div><NavLink className="button ghost" to="/login">Log in</NavLink><NavLink className="button" to="/register">Start free</NavLink></div></header>
    <section className="hero">
      <div><span className="eyebrow">Evidence-based learning analytics</span><h1>Discover what you don’t know you don’t know.</h1><p>KnowledgeBlindspot reveals hidden gaps in understanding by comparing confidence, explanations and real performance.</p><NavLink className="button large" to="/register">Explore your blindspots</NavLink></div>
      <div className="hero-panel"><div className="panel-heading">Confidence vs. accuracy</div><div className="confidence-bars"><div><span>Confidence</span><b>86%</b><i style={{width:'86%'}} /></div><div><span>Accuracy</span><b>58%</b><i style={{width:'58%'}} /></div></div><div className="diagnosis"><strong>Potential blindspot</strong><p>Dynamic dispatch confidence exceeds demonstrated mastery.</p></div></div>
    </section>
    <section id="how" className="section"><span className="eyebrow">How it works</span><h2>Evidence, not guesswork</h2><div className="steps"><article><b>01</b><h3>Assess</h3><p>Complete scenario-based questions and record confidence before submission.</p></article><article><b>02</b><h3>Diagnose</h3><p>We combine correctness, prerequisites and repeated misconceptions.</p></article><article><b>03</b><h3>Improve</h3><p>Follow targeted revision and assessments that address the evidence.</p></article></div></section>
    <section id="features" className="section muted"><span className="eyebrow">Core capabilities</span><h2>See the whole learning picture</h2><div className="feature-grid">{['Dependency graph','Confidence analysis','Inconsistency detection','Personalized revision'].map((title, i)=><article key={title}><small>0{i+1}</small><h3>{title}</h3><p>Transparent, explainable learning insight generated from assessment evidence.</p></article>)}</div></section>
    <footer><Logo /><p>Learn with evidence. Improve with direction.</p></footer>
  </>
}

function AuthPage({ mode }) {
  const navigate = useNavigate()
  const [form, setForm] = useState({ email: '', password: '', displayName: '' })
  const [error, setError] = useState('')
  const [showPassword, setShowPassword] = useState(false)
  const isRegister = mode === 'register'

  async function submit(event) {
    event.preventEvent?.()
    event.preventDefault()
    setError('')
    try {
      const auth = isRegister
        ? await register(form.email, form.password, form.displayName)
        : await login(form.email, form.password)
      saveSession(auth)
      navigate('/dashboard')
    } catch (err) {
      setError(err.response?.data?.message || 'Unable to connect to the server')
    }
  }

  return <div className="auth-layout"><div className="auth-brand"><Logo /><h1>{isRegister ? 'Build a clearer picture of your knowledge.' : 'Welcome back.'}</h1><p>Evidence-based learning insights for intentional improvement.</p></div><form className="auth-card" onSubmit={submit}><span className="eyebrow">{isRegister ? 'Create account' : 'Learner sign in'}</span><h2>{isRegister ? 'Start learning' : 'Log in'}</h2>{isRegister && <label>Display name<input required value={form.displayName} onChange={e=>setForm({...form,displayName:e.target.value})} placeholder="Alex Morgan" /></label>}<label>Email address<input required type="email" value={form.email} onChange={e=>setForm({...form,email:e.target.value})} placeholder="you@example.com" /></label><label>Password<div className="password-field"><input required type={showPassword?'text':'password'} value={form.password} onChange={e=>setForm({...form,password:e.target.value})} placeholder={isRegister?'Minimum 8 characters':'Your password'} /><button type="button" onClick={()=>setShowPassword(!showPassword)}>{showPassword?'Hide':'Show'}</button></div></label>{error && <div className="alert error">{error}</div>}<button className="button full" type="submit">{isRegister?'Create account':'Log in'}</button><p className="auth-switch">{isRegister?'Already have an account?':'New to KnowledgeBlindspot?'} <NavLink to={isRegister?'/login':'/register'}>{isRegister?'Log in':'Create account'}</NavLink></p></form></div>
}

function Dashboard() {
  const [attempts,setAttempts] = useState([])
  const [recommendations,setRecommendations] = useState([])
  useEffect(()=>{ getAttempts().then(setAttempts).catch(()=>setAttempts([])); getRecommendations().then(setRecommendations).catch(()=>setRecommendations([])) },[])
  const submitted = attempts.filter(item=>item.status==='SUBMITTED')
  const average = submitted.length ? Math.round(submitted.reduce((sum,item)=>sum+(item.score||0),0)/submitted.length) : null
  return <Shell><div className="page-header"><div><span className="eyebrow">Learner overview</span><h1>Good afternoon</h1></div><NavLink className="button" to="/subjects">Start assessment</NavLink></div><div className="metrics"><article><span>Assessments</span><strong>{submitted.length}</strong><small>{submitted.length?'Completed assessments':'Complete an assessment to begin'}</small></article><article><span>Average score</span><strong>{average===null?'—':`${average}%`}</strong><small>{average===null?'No evidence recorded yet':'Calculated from submitted attempts'}</small></article><article><span>Recommendations</span><strong>{recommendations.length}</strong><small>{recommendations.length?'Evidence-based next steps':'Generated after diagnosis'}</small></article></div><section className="dashboard-grid"><article className="panel"><h2>Learning overview</h2>{submitted.length?<div className="history-list">{submitted.slice(0,5).map(item=><div key={item.id}><b>{item.correctCount}/{item.totalCount} correct</b><span>{item.score}%</span></div>)}</div>:<div className="empty-state"><b>No assessment history</b><p>Start an assessment to generate real mastery and confidence insights.</p><NavLink className="button" to="/subjects">Browse subjects</NavLink></div>}</article><article className="panel"><h2>Recommended next steps</h2>{recommendations.length?<div className="recommendation-list">{recommendations.map(item=><article key={`${item.conceptId}-${item.type}`}><b>{item.conceptName}</b><p>{item.description}</p></article>)}</div>:<div className="empty-state"><b>Ready when you are</b><p>Recommendations are generated from your assessment evidence.</p></div>}</article></section></Shell>
}

function Subjects() {
  const [subjects,setSubjects] = useState([])
  const [search,setSearch] = useState('')
  useEffect(()=>{ getSubjects(search).then(setSubjects).catch(()=>setSubjects([])) },[search])
  return <Shell><div className="page-header"><div><span className="eyebrow">Subject explorer</span><h1>Choose a learning area</h1></div></div><div className="toolbar"><input value={search} onChange={e=>setSearch(e.target.value)} placeholder="Search subjects" /></div><div className="subject-grid">{subjects.map(subject=><article className="subject-card" key={subject.id}><span className="subject-icon">KB</span><h2>{subject.name}</h2><p>{subject.description}</p><NavLink className="button ghost" to={`/subjects/${subject.id}`}>Explore subject</NavLink></article>)}</div>{subjects.length===0&&<div className="empty-state"><b>No subjects found</b><p>Try another search or confirm that demo content is initialized.</p></div>}</Shell>
}

function SubjectDetail() {
  const { subjectId } = useParams()
  const [assessments,setAssessments] = useState([])
  useEffect(()=>{ getSubjectAssessments(subjectId).then(setAssessments).catch(()=>setAssessments([])) },[subjectId])
  return <Shell><div className="page-header"><div><span className="eyebrow">Subject assessment</span><h1>Available assessments</h1></div></div><div className="subject-grid">{assessments.map(assessment=><article className="subject-card" key={assessment.id}><h2>{assessment.title}</h2><p>{assessment.instructions}</p><NavLink className="button" to={`/assessment/${assessment.id}`}>Begin assessment</NavLink></article>)}</div>{assessments.length===0&&<div className="empty-state"><b>No assessment available</b><p>This subject may not have a published assessment yet.</p></div>}</Shell>
}

function AssessmentPage() {
  const { assessmentId } = useParams()
  const [assessment,setAssessment] = useState(null)
  const [attempt,setAttempt] = useState(null)
  const [index,setIndex] = useState(0)
  const [answers,setAnswers] = useState({})
  const [result,setResult] = useState(null)
  const [error,setError] = useState('')

  useEffect(()=>{ getAssessment(assessmentId).then(setAssessment).catch(()=>setError('Unable to load assessment')) },[assessmentId])

  async function begin() {
    setError('')
    try { setAttempt(await startAttempt(assessmentId)) } catch (err) { setError(err.response?.data?.message || 'Unable to start assessment') }
  }

  async function submit() {
    setError('')
    const payload = assessment.questions.map(question=>({
      questionId: question.id,
      selectedOptionId: answers[question.id]?.optionId,
      confidence: answers[question.id]?.confidence
    })).filter(answer=>answer.selectedOptionId && answer.confidence)
    if (payload.length !== assessment.questions.length) {
      setError('Answer every question and select a confidence rating.')
      return
    }
    try { setResult(await submitAttempt(attempt.id,{answers:payload})) } catch (err) { setError(err.response?.data?.message || 'Unable to submit assessment') }
  }

  if (result) return <Shell><div className="page-header"><div><span className="eyebrow">Assessment result</span><h1>{result.score}%</h1></div><NavLink className="button" to="/analysis">View knowledge analysis</NavLink></div><div className="metrics"><article><span>Correct answers</span><strong>{result.correctCount}</strong></article><article><span>Total questions</span><strong>{result.totalCount}</strong></article><article><span>Submitted</span><strong>Done</strong></article></div></Shell>
  if (!assessment) return <Shell><div className="empty-state"><b>Loading assessment</b></div></Shell>
  if (!attempt) return <Shell><div className="assessment-intro"><span className="eyebrow">Assessment instructions</span><h1>{assessment.title}</h1><p>{assessment.instructions}</p><p>{assessment.questions.length} questions · Your confidence is recorded before submission.</p><button className="button" onClick={begin}>Start attempt</button>{error&&<div className="alert error">{error}</div>}</div></Shell>

  const question = assessment.questions[index]
  const current = answers[question.id] || {}
  return <Shell><div className="assessment-layout"><aside className="question-nav"><b>Questions</b>{assessment.questions.map((item,itemIndex)=><button key={item.id} className={itemIndex===index?'active':''} onClick={()=>setIndex(itemIndex)}>{itemIndex+1}</button>)}</aside><section className="question-panel"><span className="eyebrow">Question {index+1} of {assessment.questions.length}</span><h1>{question.prompt}</h1><div className="options">{question.options.map(option=><button key={option.id} className={current.optionId===option.id?'selected':''} onClick={()=>setAnswers({...answers,[question.id]:{...current,optionId:option.id}})}>{option.text}</button>)}</div><div className="confidence"><b>How confident are you?</b><div>{[1,2,3,4,5].map(value=><button key={value} className={current.confidence===value?'selected':''} onClick={()=>setAnswers({...answers,[question.id]:{...current,confidence:value}})}>{value}</button>)}</div></div>{error&&<div className="alert error">{error}</div>}<div className="question-actions">{index>0&&<button className="button ghost" onClick={()=>setIndex(index-1)}>Previous</button>}<button className="button" onClick={index<assessment.questions.length-1?()=>setIndex(index+1):submit}>{index<assessment.questions.length-1?'Next':'Submit assessment'}</button></div></section></div></Shell>
}

function SimplePage({ title, description }) {
  return <Shell><div className="page-header"><div><span className="eyebrow">KnowledgeBlindspot</span><h1>{title}</h1></div></div><div className="panel"><h2>{description}</h2><div className="empty-state"><b>No evidence available</b><p>Complete assessments to populate this page with real results.</p></div></div></Shell>
}

function AnalysisPage() {
  const [diagnoses,setDiagnoses] = useState([])
  const [recommendations,setRecommendations] = useState([])
  const [followUp,setFollowUp] = useState(null)
  useEffect(()=>{ getDiagnoses().then(setDiagnoses).catch(()=>setDiagnoses([])); getRecommendations().then(setRecommendations).catch(()=>setRecommendations([])) },[])
  async function loadFollowUp(conceptId) {
    try { setFollowUp(await getFollowUp(conceptId)) } catch { setFollowUp(null) }
  }
  return <Shell><div className="page-header"><div><span className="eyebrow">Knowledge analysis</span><h1>Potential blindspots</h1></div></div><div className="dashboard-grid"><section>{diagnoses.length?diagnoses.map(diagnosis=><article className="panel diagnosis-card" key={diagnosis.id}><span className="status">{diagnosis.status}</span><h2>{diagnosis.conceptName}</h2><p>Evidence score: <b>{Math.round(diagnosis.score*100)}%</b></p><p>{diagnosis.limitations}</p>{diagnosis.evidence.map((item,index)=><div className="evidence" key={index}><b>{item.evidenceType}</b><p>{item.evidenceText}</p><small>{item.observations} observations</small></div>)}<button className="button" onClick={()=>loadFollowUp(diagnosis.conceptId)}>Get diagnostic follow-up</button></article>):<div className="empty-state"><b>No diagnosis yet</b><p>Submit assessments to create evidence-based analysis.</p></div>}</section><aside className="panel"><h2>Personalized recommendations</h2>{recommendations.length?recommendations.map(item=><article className="recommendation" key={item.conceptId}><b>{item.conceptName}</b><p>{item.description}</p></article>):<p>No recommendations are currently supported by evidence.</p>}</aside></div>{followUp&&<div className="panel follow-up"><span className="eyebrow">Diagnostic follow-up</span><h2>{followUp.prompt}</h2><div className="options">{followUp.options.map(option=><button key={option.id}>{option.text}</button>)}</div></div>}</Shell>
}

function App() {
  return <BrowserRouter><Routes>
    <Route path="/" element={<Landing />} />
    <Route path="/login" element={<AuthPage mode="login" />} />
    <Route path="/register" element={<AuthPage mode="register" />} />
    <Route path="/dashboard" element={<Protected><Dashboard /></Protected>} />
    <Route path="/subjects" element={<Protected><Subjects /></Protected>} />
    <Route path="/subjects/:subjectId" element={<Protected><SubjectDetail /></Protected>} />
    <Route path="/assessment/:assessmentId" element={<Protected><AssessmentPage /></Protected>} />
    <Route path="/analysis" element={<Protected><AnalysisPage /></Protected>} />
    <Route path="/recommendations" element={<Protected><AnalysisPage /></Protected>} />
    <Route path="/profile" element={<Protected><SimplePage title="Profile & Settings" description="Account preferences" /></Protected>} />
  </Routes></BrowserRouter>
}

createRoot(document.getElementById('root')).render(<App />)
