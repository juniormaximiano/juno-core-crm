import { useEffect, useState, type FormEvent } from 'react'
import {
  ApiError,
  createCompany,
  createContact,
  deactivateCompany,
  deactivateContact,
  getActiveCompanies,
  getCompanies,
  getContacts,
  type Company,
  type Contact,
  type PageResult,
} from './api'

type Section = 'companies' | 'contacts'

function App() {
  const [section, setSection] = useState<Section>('companies')
  const [companies, setCompanies] = useState<PageResult<Company> | null>(null)
  const [activeCompanyOptions, setActiveCompanyOptions] = useState<Company[]>([])
  const [contacts, setContacts] = useState<PageResult<Contact> | null>(null)
  const [companyPage, setCompanyPage] = useState(0)
  const [contactPage, setContactPage] = useState(0)
  const [showCompanyForm, setShowCompanyForm] = useState(false)
  const [showContactForm, setShowContactForm] = useState(false)
  const [loading, setLoading] = useState(true)
  const [saving, setSaving] = useState(false)
  const [error, setError] = useState<ApiError | Error | null>(null)

  async function refreshCompanies(page = companyPage) {
    const result = await getCompanies(page)
    setCompanies(result)
  }

  async function refreshContacts(page = contactPage) {
    const result = await getContacts(page)
    setContacts(result)
  }

  async function refreshActiveCompanies() {
    setActiveCompanyOptions(await getActiveCompanies())
  }

  useEffect(() => {
    let current = true
    setLoading(true)
    setError(null)
    Promise.all([getCompanies(companyPage), getContacts(contactPage), getActiveCompanies()])
      .then(([companyResult, contactResult, activeCompanyResult]) => {
        if (current) {
          setCompanies(companyResult)
          setContacts(contactResult)
          setActiveCompanyOptions(activeCompanyResult)
        }
      })
      .catch((reason: unknown) => {
        if (current) setError(reason instanceof Error ? reason : new Error('Falha ao carregar os dados.'))
      })
      .finally(() => {
        if (current) setLoading(false)
      })
    return () => {
      current = false
    }
  }, [companyPage, contactPage])

  async function submitCompany(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    const form = event.currentTarget
    const values = new FormData(form)
    setSaving(true)
    setError(null)
    try {
      await createCompany({
        clientName: String(values.get('clientName')),
        companyName: String(values.get('companyName')),
        email: String(values.get('email')),
        phone: String(values.get('phone')),
      })
      form.reset()
      setShowCompanyForm(false)
      await Promise.all([refreshCompanies(), refreshActiveCompanies()])
    } catch (reason) {
      setError(reason instanceof Error ? reason : new Error('Falha ao criar empresa.'))
    } finally {
      setSaving(false)
    }
  }

  async function submitContact(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    const form = event.currentTarget
    const values = new FormData(form)
    setSaving(true)
    setError(null)
    try {
      await createContact(Number(values.get('companyId')), {
        name: String(values.get('name')),
        role: String(values.get('role')),
        email: String(values.get('email')),
        phone: String(values.get('phone')),
      })
      form.reset()
      setShowContactForm(false)
      await refreshContacts()
    } catch (reason) {
      setError(reason instanceof Error ? reason : new Error('Falha ao criar contato.'))
    } finally {
      setSaving(false)
    }
  }

  async function runAction(action: () => Promise<unknown>, refresh: () => Promise<void>) {
    setSaving(true)
    setError(null)
    try {
      await action()
      await refresh()
    } catch (reason) {
      setError(reason instanceof Error ? reason : new Error('Falha ao atualizar o registro.'))
    } finally {
      setSaving(false)
    }
  }

  const currentPageActiveCompanies = companies?.content.filter((company) => company.activeCompany).length ?? 0
  const activeContacts = contacts?.content.filter((contact) => contact.active).length ?? 0

  return (
    <div className="app-shell">
      <aside className="sidebar">
        <a className="brand" href="#inicio" aria-label="Juno CRM, início">
          <span className="brand-mark">J</span>
          <span>juno<span className="brand-light">crm</span></span>
        </a>
        <p className="sidebar-label">ESPAÇO DE TRABALHO</p>
        <nav className="main-nav" aria-label="Navegação principal">
          <button className={section === 'companies' ? 'nav-item active' : 'nav-item'} onClick={() => setSection('companies')}>
            <span className="nav-icon">▦</span> Empresas
          </button>
          <button className={section === 'contacts' ? 'nav-item active' : 'nav-item'} onClick={() => setSection('contacts')}>
            <span className="nav-icon">◎</span> Contatos
          </button>
        </nav>
        <div className="sidebar-bottom">
          <span className="status-dot" /> API REST local · localhost:8080
        </div>
      </aside>

      <main className="main-content" id="inicio">
        <header className="topbar">
          <span className="breadcrumb">Visão geral <span>/</span> {section === 'companies' ? 'Empresas' : 'Contatos'}</span>
          <span className="avatar" aria-label="Perfil">J</span>
        </header>

        <section className="page-heading">
          <div>
            <p className="eyebrow">RELACIONAMENTOS, EM ORDEM</p>
            <h1>{section === 'companies' ? 'Empresas' : 'Contatos'}</h1>
            <p className="page-description">Acompanhe seus clientes e mantenha as conversas próximas.</p>
          </div>
          <button
            className="button button-primary"
            onClick={() => section === 'companies' ? setShowCompanyForm((shown) => !shown) : setShowContactForm((shown) => !shown)}
          >
            <span aria-hidden="true">＋</span> {section === 'companies' ? 'Nova empresa' : 'Novo contato'}
          </button>
        </section>

        <section className="stats-grid" aria-label="Resumo da página">
          <article className="stat-card">
            <span className="stat-icon green">▦</span>
            <div><span className="stat-label">Empresas cadastradas</span><strong>{companies?.totalElements ?? '—'}</strong></div>
            <span className="stat-note">{currentPageActiveCompanies} ativas nesta página</span>
          </article>
          <article className="stat-card">
            <span className="stat-icon lilac">◎</span>
            <div><span className="stat-label">Contatos cadastrados</span><strong>{contacts?.totalElements ?? '—'}</strong></div>
            <span className="stat-note">{activeContacts} ativos nesta página</span>
          </article>
          <article className="stat-card accent-card">
            <span className="stat-spark">✳</span>
            <div><span className="stat-label">Organização</span><strong>Juno Core CRM</strong></div>
            <span className="stat-note">Seus relacionamentos, em um só lugar</span>
          </article>
        </section>

        {error && <ErrorBanner error={error} onClose={() => setError(null)} />}

        {showCompanyForm && section === 'companies' && (
          <form className="form-panel" onSubmit={submitCompany}>
            <div className="form-heading"><div><p className="eyebrow">NOVO REGISTRO</p><h2>Cadastrar empresa</h2></div><button className="icon-button" type="button" onClick={() => setShowCompanyForm(false)} aria-label="Fechar">×</button></div>
            <div className="form-grid">
              <Field label="Nome do cliente" name="clientName" placeholder="Nome do cliente" />
              <Field label="Nome da empresa" name="companyName" placeholder="Ex.: Acme Ltda." />
              <Field label="E-mail" name="email" type="email" placeholder="contato@example.com" />
              <Field label="Telefone" name="phone" placeholder="+55 11 00000-0000" />
            </div>
            <div className="form-actions"><button className="button button-quiet" type="button" onClick={() => setShowCompanyForm(false)}>Cancelar</button><button className="button button-primary" disabled={saving}>{saving ? 'Salvando…' : 'Salvar empresa'}</button></div>
          </form>
        )}

        {showContactForm && section === 'contacts' && (
          <form className="form-panel" onSubmit={submitContact}>
            <div className="form-heading"><div><p className="eyebrow">NOVO REGISTRO</p><h2>Cadastrar contato</h2></div><button className="icon-button" type="button" onClick={() => setShowContactForm(false)} aria-label="Fechar">×</button></div>
            <div className="form-grid">
              <label className="field"><span>Empresa</span><select name="companyId" required defaultValue=""><option value="" disabled>Selecione uma empresa</option>{activeCompanyOptions.map((company) => <option key={company.idCompany} value={company.idCompany}>{company.companyName}</option>)}</select></label>
              <Field label="Nome" name="name" placeholder="Nome do contato" />
              <Field label="Cargo" name="role" placeholder="Ex.: Compras" />
              <Field label="E-mail" name="email" type="email" placeholder="contato@example.com" />
              <Field label="Telefone" name="phone" placeholder="+55 11 00000-0000" />
            </div>
            <div className="form-actions"><button className="button button-quiet" type="button" onClick={() => setShowContactForm(false)}>Cancelar</button><button className="button button-primary" disabled={saving || activeCompanyOptions.length === 0}>{saving ? 'Salvando…' : 'Salvar contato'}</button></div>
          </form>
        )}

        <section className="list-panel">
          <div className="list-toolbar">
            <div className="tabs" role="tablist" aria-label="Tipo de registro">
              <button role="tab" aria-selected={section === 'companies'} className={section === 'companies' ? 'tab active' : 'tab'} onClick={() => setSection('companies')}>Empresas <span>{companies?.totalElements ?? '—'}</span></button>
              <button role="tab" aria-selected={section === 'contacts'} className={section === 'contacts' ? 'tab active' : 'tab'} onClick={() => setSection('contacts')}>Contatos <span>{contacts?.totalElements ?? '—'}</span></button>
            </div>
            <button className="button button-quiet refresh-button" onClick={() => void (section === 'companies' ? refreshCompanies() : refreshContacts())} disabled={loading}>↻ Atualizar</button>
          </div>

          {loading ? <div className="empty-state">Carregando registros…</div> : section === 'companies' ? (
            <CompanyTable
              companies={companies?.content ?? []}
              busy={saving}
              onDeactivate={(id) => void runAction(() => deactivateCompany(id), async () => {
                await Promise.all([refreshCompanies(), refreshActiveCompanies()])
              })}
            />
          ) : (
            <ContactTable
              contacts={contacts?.content ?? []}
              busy={saving}
              onDeactivate={(id) => void runAction(() => deactivateContact(id), refreshContacts)}
            />
          )}

          <Pagination
            page={section === 'companies' ? companies : contacts}
            onPageChange={section === 'companies' ? setCompanyPage : setContactPage}
          />
        </section>
        <footer className="footer">Juno Core CRM <span>•</span> API REST para empresas e contatos</footer>
      </main>
    </div>
  )
}

function Field({ label, name, placeholder, type = 'text' }: { label: string; name: string; placeholder: string; type?: 'text' | 'email' }) {
  return <label className="field"><span>{label}</span><input name={name} type={type} placeholder={placeholder} required /></label>
}

function ErrorBanner({ error, onClose }: { error: Error; onClose: () => void }) {
  const fields = error instanceof ApiError ? error.fields : []
  return (
    <div className="error-banner" role="alert">
      <div><strong>{error.message}</strong>{fields.length > 0 && <ul>{fields.map((item, index) => <li key={`${item.field}-${index}`}><b>{item.field}</b>: {item.message}</li>)}</ul>}</div>
      <button className="icon-button" onClick={onClose} aria-label="Fechar aviso">×</button>
    </div>
  )
}

function CompanyTable({ companies, busy, onDeactivate }: { companies: Company[]; busy: boolean; onDeactivate: (id: number) => void }) {
  if (companies.length === 0) return <div className="empty-state"><span className="empty-icon">▦</span><strong>Nenhuma empresa nesta página</strong><span>Cadastre uma empresa para começar a organizar seus relacionamentos.</span></div>
  return (
    <div className="table-scroll"><table><thead><tr><th>EMPRESA</th><th>CONTATO PRINCIPAL</th><th>E-MAIL</th><th>STATUS</th><th></th></tr></thead><tbody>
      {companies.map((company) => <tr key={company.idCompany}>
        <td><div className="name-cell"><span className="company-avatar">{company.companyName.slice(0, 1).toUpperCase()}</span><div><strong>{company.companyName}</strong><small>Adicionada em {company.createdAt || '—'}</small></div></div></td>
        <td>{company.clientName}</td><td>{company.email}</td>
        <td><Status active={company.activeCompany} /></td>
        <td>{company.activeCompany && <button className="text-button" disabled={busy} onClick={() => onDeactivate(company.idCompany)}>Desativar</button>}</td>
      </tr>)}
    </tbody></table></div>
  )
}

function ContactTable({ contacts, busy, onDeactivate }: { contacts: Contact[]; busy: boolean; onDeactivate: (id: number) => void }) {
  if (contacts.length === 0) return <div className="empty-state"><span className="empty-icon">◎</span><strong>Nenhum contato nesta página</strong><span>Cadastre contatos e associe-os às empresas existentes.</span></div>
  return (
    <div className="table-scroll"><table><thead><tr><th>CONTATO</th><th>CARGO</th><th>EMPRESA</th><th>E-MAIL</th><th>STATUS</th><th></th></tr></thead><tbody>
      {contacts.map((contact) => <tr key={contact.idContact}>
        <td><div className="name-cell"><span className="contact-avatar">{contact.name.slice(0, 1).toUpperCase()}</span><strong>{contact.name}</strong></div></td>
        <td>{contact.role}</td><td>Empresa #{contact.idCompany}</td><td>{contact.email}</td>
        <td><Status active={contact.active} /></td>
        <td>{contact.active && <button className="text-button" disabled={busy} onClick={() => onDeactivate(contact.idContact)}>Desativar</button>}</td>
      </tr>)}
    </tbody></table></div>
  )
}

function Status({ active }: { active: boolean }) {
  return <span className={active ? 'status-pill active' : 'status-pill inactive'}><span />{active ? 'Ativo' : 'Inativo'}</span>
}

function Pagination({ page, onPageChange }: { page: PageResult<unknown> | null; onPageChange: (page: number) => void }) {
  if (!page || page.totalPages <= 1) return <div className="pagination pagination-empty"><span>{page?.totalElements ?? 0} registros</span></div>
  return <div className="pagination"><span>Página {page.number + 1} de {page.totalPages} <span className="muted">· {page.totalElements} registros</span></span><div><button className="button button-quiet" disabled={page.number === 0} onClick={() => onPageChange(page.number - 1)}>Anterior</button><button className="button button-quiet" disabled={page.number + 1 >= page.totalPages} onClick={() => onPageChange(page.number + 1)}>Próxima</button></div></div>
}

export default App
