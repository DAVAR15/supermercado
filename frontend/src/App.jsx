import { useEffect, useMemo, useState } from 'react';
import { Navigate, NavLink, Route, Routes, useNavigate } from 'react-router-dom';
import {
  Banknote,
  Boxes,
  ClipboardList,
  Eye,
  Loader2,
  LogOut,
  Pencil,
  Plus,
  RefreshCw,
  ScanBarcode,
  ShieldCheck,
  ShoppingBasket,
  Trash2,
  Users,
  X,
} from 'lucide-react';
import { setAuthToken } from './api/client';
import {
  createCashier,
  createCustomer,
  createProduct,
  deleteCashier,
  deleteCustomer,
  deleteProduct,
  finalizeManualSale,
  getSimulationReport,
  getSimulationStatus,
  listCashiers,
  listCustomers,
  listProducts,
  login,
  updateCashier,
  updateCustomer,
  updateProduct,
} from './api/supermarketApi';

const emptyStatus = {
  estado: 'CREATED',
  clientesPendientes: 0,
  clientesAtendidos: 0,
  cajeras: [],
};

const PAYMENT_TIME_MILLIS = 90_000;

export default function App() {
  const [session, setSession] = useState(() => {
    const stored = window.localStorage.getItem('supermarket-session');
    return stored ? JSON.parse(stored) : null;
  });

  useEffect(() => {
    setAuthToken(session?.accessToken);
    if (session) {
      window.localStorage.setItem('supermarket-session', JSON.stringify(session));
    } else {
      window.localStorage.removeItem('supermarket-session');
    }
  }, [session]);

  return (
    <Routes>
      <Route path="/login" element={<LoginPage onLogin={setSession} />} />
      <Route
        path="/*"
        element={
          session ? (
            <Workspace session={session} onLogout={() => setSession(null)} />
          ) : (
            <Navigate to="/login" replace />
          )
        }
      />
    </Routes>
  );
}

function LoginPage({ onLogin }) {
  const [username, setUsername] = useState('admin');
  const [password, setPassword] = useState('admin123');
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const navigate = useNavigate();

  async function handleSubmit(event) {
    event.preventDefault();
    setLoading(true);
    setError('');
    try {
      const response = await login({ username, password });
      onLogin(response);
      navigate('/');
    } catch (exception) {
      setError(readError(exception, 'No fue posible iniciar sesion'));
    } finally {
      setLoading(false);
    }
  }

  return (
    <main className="login-shell">
      <section className="login-panel">
        <div className="brand-mark">
          <ShoppingBasket size={32} />
        </div>
        <h1>Simulador de Supermercado</h1>
        <p>Ingreso operativo</p>
        <form onSubmit={handleSubmit} className="stack">
          <label>
            Usuario
            <input value={username} onChange={(event) => setUsername(event.target.value)} />
          </label>
          <label>
            Password
            <input
              value={password}
              onChange={(event) => setPassword(event.target.value)}
              type="password"
            />
          </label>
          {error && <div className="error-line">{error}</div>}
          <button className="primary-button" disabled={loading} type="submit">
            {loading ? <Loader2 className="spin" size={18} /> : <ShieldCheck size={18} />}
            Ingresar
          </button>
        </form>
      </section>
    </main>
  );
}

function Workspace({ session, onLogout }) {
  const [products, setProducts] = useState([]);
  const [customers, setCustomers] = useState([]);
  const [cashiers, setCashiers] = useState([]);
  const [status, setStatus] = useState(emptyStatus);
  const [notice, setNotice] = useState('');
  const isAdmin = session.role === 'ADMIN';

  async function refreshAll() {
    const [productData, customerData, cashierData, statusData] = await Promise.all([
      listProducts(),
      listCustomers(),
      listCashiers(),
      getSimulationStatus(),
    ]);
    setProducts(productData);
    setCustomers(customerData);
    setCashiers(cashierData);
    setStatus(statusData);
  }

  useEffect(() => {
    refreshAll().catch((exception) => setNotice(readError(exception, 'No fue posible cargar datos')));
  }, []);

  useEffect(() => {
    const timer = window.setInterval(() => {
      getSimulationStatus()
        .then(setStatus)
        .catch((exception) => setNotice(readError(exception, 'No fue posible actualizar estado')));
    }, 1000);
    return () => window.clearInterval(timer);
  }, []);

  return (
    <div className="app-shell">
      <aside className="sidebar">
        <div className="sidebar-brand">
          <ShoppingBasket size={24} />
          <span>Supermercado</span>
        </div>
        <nav>
          <NavLink to="/" end>
            <ScanBarcode size={18} />
            Simulacion
          </NavLink>
          <NavLink to="/catalog">
            <Boxes size={18} />
            Productos
          </NavLink>
          <NavLink to="/customers">
            <Users size={18} />
            Clientes
          </NavLink>
          <NavLink to="/cashiers">
            <Banknote size={18} />
            Cajeras
          </NavLink>
          <NavLink to="/reports">
            <ClipboardList size={18} />
            Reportes
          </NavLink>
        </nav>
        <div className="session-box">
          <div>
            <strong>{session.username}</strong>
            <span>{session.role}</span>
          </div>
          <button className="icon-button" onClick={onLogout} title="Cerrar sesion">
            <LogOut size={18} />
          </button>
        </div>
      </aside>

      <main className="content">
        <header className="topbar">
          <div>
            <h1>Panel de simulacion</h1>
            <p>Estado operativo en tiempo real por API REST</p>
          </div>
          <button className="ghost-button" onClick={() => refreshAll()}>
            <RefreshCw size={18} />
            Actualizar
          </button>
        </header>

        {notice && (
          <button className="notice" onClick={() => setNotice('')}>
            {notice}
          </button>
        )}

        <Routes>
          <Route
            path="/"
            element={
              <SimulationPage
                cashiers={cashiers}
                customers={customers}
                products={products}
                isAdmin={isAdmin}
                onChange={refreshAll}
                setNotice={setNotice}
                status={status}
              />
            }
          />
          <Route
            path="/catalog"
            element={
              <CatalogPage
                isAdmin={isAdmin}
                onChange={refreshAll}
                products={products}
                setNotice={setNotice}
              />
            }
          />
          <Route
            path="/customers"
            element={
              <CustomersPage
                customers={customers}
                isAdmin={isAdmin}
                onChange={refreshAll}
                products={products}
                setNotice={setNotice}
              />
            }
          />
          <Route
            path="/cashiers"
            element={
              <CashiersPage
                cashiers={cashiers}
                isAdmin={isAdmin}
                onChange={refreshAll}
                setNotice={setNotice}
              />
            }
          />
          <Route
            path="/reports"
            element={
              <ReportsPage setNotice={setNotice} />
            }
          />
        </Routes>
      </main>
    </div>
  );
}

function SimulationPage({ cashiers, customers, products, isAdmin, onChange, setNotice, status }) {
  const [checkoutForm, setCheckoutForm] = useState({
    clienteId: '__general',
    clienteNombre: 'Cliente general',
    cajeraId: '',
    items: {},
  });

  const selectedCustomer = customers.find((customer) => customer.id === checkoutForm.clienteId);
  const selectedItemsTotal = useMemo(
    () => calculateSelectedItemsTotal(products, checkoutForm.items),
    [products, checkoutForm.items],
  );
  const selectedItemsTime = useMemo(
    () => calculateSelectedItemsTime(products, checkoutForm.items),
    [products, checkoutForm.items],
  );
  useEffect(() => {
    if (checkoutForm.cajeraId && !cashiers.some((cashier) => cashier.id === checkoutForm.cajeraId)) {
      setCheckoutForm((current) => ({ ...current, cajeraId: '' }));
    }
  }, [cashiers, checkoutForm.cajeraId]);

  function selectCustomer(clienteId) {
    if (clienteId === '__general') {
      setCheckoutForm({
        ...checkoutForm,
        clienteId,
        clienteNombre: 'Cliente general',
        items: {},
      });
      return;
    }

    if (clienteId === '__new') {
      setCheckoutForm({
        ...checkoutForm,
        clienteId,
        clienteNombre: '',
        items: {},
      });
      return;
    }

    const customer = customers.find((current) => current.id === clienteId);
    setCheckoutForm({
      ...checkoutForm,
      clienteId,
      clienteNombre: customer?.nombre ?? '',
      items: customerItemsToMap(customer),
    });
  }

  function buildItemsPayload() {
    return Object.entries(checkoutForm.items)
      .filter(([, cantidad]) => Number(cantidad) > 0)
      .map(([productoId, cantidad]) => ({ productoId, cantidad: Number(cantidad) }));
  }

  function validateCheckoutForm(itemsPayload) {
    if (!checkoutForm.clienteNombre.trim()) {
      setNotice('Debe escribir el nombre del cliente');
      return false;
    }

    if (itemsPayload.length === 0) {
      setNotice('Debe seleccionar al menos un producto');
      return false;
    }

    return true;
  }

  async function saveCustomerCart() {
    if (checkoutForm.clienteId === '__general') {
      setNotice('El cliente general no se guarda como cliente registrado');
      return null;
    }

    const itemsPayload = buildItemsPayload();
    if (!validateCheckoutForm(itemsPayload)) {
      return null;
    }

    if (checkoutForm.clienteId === '__new') {
      const createdCustomer = await createCustomer({
        nombre: checkoutForm.clienteNombre,
        items: itemsPayload,
      });
      setCheckoutForm((current) => ({
        ...current,
        clienteId: createdCustomer.id,
        clienteNombre: createdCustomer.nombre,
        items: customerItemsToMap(createdCustomer),
      }));
      return createdCustomer;
    }

    const updatedCustomer = await updateCustomer(checkoutForm.clienteId, {
      nombre: checkoutForm.clienteNombre,
      items: itemsPayload,
    });
    setCheckoutForm((current) => ({
      ...current,
      clienteNombre: updatedCustomer.nombre,
      items: customerItemsToMap(updatedCustomer),
    }));
    return updatedCustomer;
  }

  async function handleSaveCustomer(event) {
    event.preventDefault();
    try {
      const savedCustomer = await saveCustomerCart();
      if (!savedCustomer) {
        return;
      }
      await onChange();
      setCheckoutForm((current) => ({
        ...current,
        clienteId: savedCustomer.id,
        clienteNombre: savedCustomer.nombre,
        items: customerItemsToMap(savedCustomer),
      }));
      setNotice(checkoutForm.clienteId === '__new' ? 'Cliente creado' : 'Cambios del cliente guardados');
    } catch (exception) {
      setNotice(readError(exception, 'No fue posible guardar el cliente'));
    }
  }

  async function handleCheckoutSubmit(event) {
    event.preventDefault();
    if (checkoutForm.clienteId !== '__new' && checkoutForm.clienteId !== '__general' && !checkoutForm.clienteId) {
      setNotice('Debe seleccionar un cliente');
      return;
    }

    try {
      let clienteId = checkoutForm.clienteId === '__general' ? null : checkoutForm.clienteId;
      let clienteNombre = checkoutForm.clienteNombre;
      const itemsPayload = buildItemsPayload();

      if (!validateCheckoutForm(itemsPayload)) {
        return;
      }

      if (checkoutForm.clienteId === '__new') {
        const createdCustomer = await saveCustomerCart();
        if (!createdCustomer) {
          return;
        }
        clienteId = createdCustomer.id;
        clienteNombre = createdCustomer.nombre;
      } else if (checkoutForm.clienteId !== '__general') {
        const updatedCustomer = await saveCustomerCart();
        if (!updatedCustomer) {
          return;
        }
        clienteNombre = updatedCustomer.nombre;
      }

      await finalizeManualSale({
        clienteId,
        clienteNombre,
        cajeraId: checkoutForm.cajeraId || null,
        items: itemsPayload,
      });
      setNotice(
        checkoutForm.clienteId === '__general'
          ? 'Venta finalizada para cliente general'
          : 'Cambios del cliente guardados y venta finalizada',
      );
      setCheckoutForm({ clienteId: '__general', clienteNombre: 'Cliente general', cajeraId: '', items: {} });
      await onChange();
    } catch (exception) {
      setNotice(readError(exception, 'Error al finalizar la venta'));
    }
  }

  return (
    <section className="dashboard-grid">
      <div className="summary-strip">
        <Metric icon={<ClipboardList size={20} />} label="Modo" value="Venta manual" />
        <Metric icon={<Users size={20} />} label="Ventas" value={status.clientesAtendidos} />
        <Metric icon={<Eye size={20} />} label="Productos" value={products.length} />
        <Metric icon={<Banknote size={20} />} label="Cajeras" value={cashiers.length} />
      </div>

      <section className="two-column">
        <section className="panel wide-panel" style={{ flex: 2 }}>
          <div className="panel-title">
            <div>
              <h2>Cajeras disponibles</h2>
              <p>Selecciona una al registrar la venta si deseas asociarla al cobro</p>
            </div>
          </div>
          <div className="cashier-grid">
            {cashiers.length === 0 ? (
              <EmptyLine text="Crea cajeras si quieres asociarlas a una venta" />
            ) : (
              cashiers.map((cashier) => (
                <article className="cashier-card" key={cashier.id}>
                  <div style={{ display: 'flex', alignItems: 'center', gap: '12px' }}>
                    <div className="cashier-icon">
                      <Banknote size={24} />
                    </div>
                    <div>
                      <h3>{cashier.nombre}</h3>
                      <p>Disponible para registrar ventas</p>
                    </div>
                  </div>
                </article>
              ))
            )}
          </div>
        </section>

        <form className="panel form-panel" onSubmit={handleCheckoutSubmit} style={{ flex: 1, alignSelf: 'start' }}>
          <div className="panel-title">
            <h2>Registrar venta</h2>
          </div>
          <fieldset disabled={!isAdmin}>
            <label>
              Cliente
              <select
                value={checkoutForm.clienteId}
                onChange={(event) => selectCustomer(event.target.value)}
              >
                <option value="__general">Cliente general</option>
                <option value="__new">Registrar nuevo cliente</option>
                {customers.map((customer) => (
                  <option key={customer.id} value={customer.id}>
                    {customer.nombre} ({customer.items?.length || 0} productos)
                  </option>
                ))}
              </select>
            </label>
            <Field
              label="Nombre del cliente"
              value={checkoutForm.clienteNombre}
              onChange={(clienteNombre) => setCheckoutForm({ ...checkoutForm, clienteNombre })}
            />
            <ProductPicker
              products={products}
              selectedItems={checkoutForm.items}
              onChange={(items) => setCheckoutForm({ ...checkoutForm, items })}
            />
            <div className="selected-customer-summary">
              <div>
                <span>Total compra</span>
                <strong>{currency(selectedItemsTotal)}</strong>
              </div>
              <div>
                <span>Tiempo estimado</span>
                <strong>{formatDuration(selectedItemsTime + PAYMENT_TIME_MILLIS)}</strong>
              </div>
              <div>
                <span>Incluye pago</span>
                <strong>{formatDuration(PAYMENT_TIME_MILLIS)}</strong>
              </div>
              {checkoutForm.clienteId !== '__general' && checkoutForm.clienteId !== '__new' && selectedCustomer && (
                <div>
                  <span>Cliente seleccionado</span>
                  <strong>{selectedCustomer.nombre}</strong>
                </div>
              )}
            </div>
            <label>
              Cajera Destino
              <select
                value={checkoutForm.cajeraId}
                onChange={(event) => setCheckoutForm({ ...checkoutForm, cajeraId: event.target.value })}
              >
                <option value="">Automatica</option>
                {cashiers.map((cashier) => (
                  <option key={cashier.id} value={cashier.id}>{cashier.nombre}</option>
                ))}
              </select>
            </label>
            <div className="button-row" style={{ marginTop: '16px' }}>
              <button
                className="ghost-button"
                disabled={checkoutForm.clienteId === '__general'}
                onClick={handleSaveCustomer}
                type="button"
              >
                <ClipboardList size={18} />
                Guardar cambios del cliente
              </button>
              <button className="primary-button" type="submit">
                <Plus size={18} />
                Finalizar venta
              </button>
            </div>
          </fieldset>
        </form>
      </section>
    </section>
  );
}

function CatalogPage({ isAdmin, onChange, products, setNotice }) {
  const [form, setForm] = useState({ nombre: '', precio: '', tiempoCobroSegundos: '1' });
  const [editingId, setEditingId] = useState('');

  async function handleSubmit(event) {
    event.preventDefault();
    try {
      const payload = {
        nombre: form.nombre,
        precio: Number(form.precio),
        tiempoCobroMillis: secondsToMillis(form.tiempoCobroSegundos),
      };
      if (editingId) {
        await updateProduct(editingId, payload);
      } else {
        await createProduct(payload);
      }
      const wasEditing = Boolean(editingId);
      cancelEdit();
      setNotice(wasEditing ? 'Producto actualizado' : 'Producto creado');
      await onChange();
    } catch (exception) {
      setNotice(readError(exception, 'No fue posible guardar producto'));
    }
  }

  function editProduct(product) {
    setEditingId(product.id);
    setForm({
      nombre: product.nombre,
      precio: String(product.precio),
      tiempoCobroSegundos: millisToSecondsInput(product.tiempoCobroMillis),
    });
  }

  function cancelEdit() {
    setEditingId('');
    setForm({ nombre: '', precio: '', tiempoCobroSegundos: '1' });
  }

  async function removeProduct(id) {
    try {
      await deleteProduct(id);
      if (editingId === id) {
        cancelEdit();
      }
      setNotice('Producto eliminado');
      await onChange();
    } catch (exception) {
      setNotice(readError(exception, 'No fue posible eliminar producto'));
    }
  }

  return (
    <section className="two-column">
      <FormPanel
        title={editingId ? 'Editar producto' : 'Nuevo producto'}
        disabled={!isAdmin}
        onSubmit={handleSubmit}
        onCancel={editingId ? cancelEdit : null}
      >
        <Field label="Nombre" value={form.nombre} onChange={(nombre) => setForm({ ...form, nombre })} />
        <Field label="Precio" type="number" value={form.precio} onChange={(precio) => setForm({ ...form, precio })} />
        <Field
          label="Tiempo de cobro (segundos)"
          type="number"
          value={form.tiempoCobroSegundos}
          onChange={(tiempoCobroSegundos) => setForm({ ...form, tiempoCobroSegundos })}
        />
      </FormPanel>
      <section className="panel">
        <div className="panel-title">
          <h2>Catalogo</h2>
          <span className="count-pill">{products.length}</span>
        </div>
        <div className="list">
          {products.map((product) => (
            <div className="list-row" key={product.id}>
              <div>
                <strong>{product.nombre}</strong>
                <span>{formatDuration(product.tiempoCobroMillis)}</span>
              </div>
              <strong>{currency(product.precio)}</strong>
              {isAdmin && (
                <RowActions
                  onDelete={() => removeProduct(product.id)}
                  onEdit={() => editProduct(product)}
                />
              )}
            </div>
          ))}
          {products.length === 0 && <EmptyLine text="Sin productos registrados" />}
        </div>
      </section>
    </section>
  );
}

function CustomersPage({ customers, isAdmin, onChange, products, setNotice }) {
  const [customerName, setCustomerName] = useState('');
  const [selectedItems, setSelectedItems] = useState({});
  const [editingCustomerId, setEditingCustomerId] = useState('');

  async function handleCustomerSubmit(event) {
    event.preventDefault();
    try {
      const itemsPayload = Object.entries(selectedItems)
        .filter(([, cantidad]) => cantidad > 0)
        .map(([productoId, cantidad]) => ({ productoId, cantidad }));
        
      if (itemsPayload.length === 0) {
        setNotice('Debe seleccionar al menos un producto');
        return;
      }
      
      const payload = { nombre: customerName, items: itemsPayload };
      if (editingCustomerId) {
        await updateCustomer(editingCustomerId, payload);
      } else {
        await createCustomer(payload);
      }
      const wasEditing = Boolean(editingCustomerId);
      cancelCustomerEdit();
      setNotice(wasEditing ? 'Cliente actualizado' : 'Cliente creado');
      await onChange();
    } catch (exception) {
      setNotice(readError(exception, 'No fue posible guardar cliente'));
    }
  }

  function editCustomer(customer) {
    setEditingCustomerId(customer.id);
    setCustomerName(customer.nombre);
    
    const itemsMap = {};
    if (customer.items) {
        customer.items.forEach(item => {
            itemsMap[item.producto.id] = item.cantidad;
        });
    }
    setSelectedItems(itemsMap);
  }

  function cancelCustomerEdit() {
    setEditingCustomerId('');
    setCustomerName('');
    setSelectedItems({});
  }

  async function removeCustomer(id) {
    try {
      await deleteCustomer(id);
      if (editingCustomerId === id) {
        cancelCustomerEdit();
      }
      setNotice('Cliente eliminado');
      await onChange();
    } catch (exception) {
      setNotice(readError(exception, 'No fue posible eliminar cliente'));
    }
  }

  const customerTotals = useMemo(
    () => customers.reduce((total, customer) => total + Number(customer.total), 0),
    [customers],
  );

  return (
    <section className="dashboard-grid">
      <div className="summary-strip">
        <Metric icon={<Users size={20} />} label="Clientes" value={customers.length} />
        <Metric icon={<Banknote size={20} />} label="Total en cola" value={currency(customerTotals)} />
        <Metric icon={<ScanBarcode size={20} />} label="Productos" value={products.length} />
      </div>
      <section className="two-column">
        <FormPanel
          title={editingCustomerId ? 'Editar cliente' : 'Nuevo cliente'}
          disabled={!isAdmin}
          onSubmit={handleCustomerSubmit}
          onCancel={editingCustomerId ? cancelCustomerEdit : null}
        >
          <Field label="Nombre" value={customerName} onChange={setCustomerName} />
          <ProductPicker products={products} selectedItems={selectedItems} onChange={setSelectedItems} />
        </FormPanel>
        
        <section className="panel">
          <div className="panel-title">
            <h2>Clientes</h2>
            <span className="count-pill">{customers.length}</span>
          </div>
          <div className="list">
            {customers.map((customer) => (
              <div className="list-row" key={customer.id}>
                <div style={{ flex: 1 }}>
                  <strong>{customer.nombre}</strong>
                  <span>{currency(customer.total)}</span>
                  <div style={{ fontSize: '12px', color: '#666', marginTop: '4px' }}>
                    {customer.items?.map(item => `${item.producto.nombre} (x${item.cantidad})`).join(', ') || 'Sin productos'}
                  </div>
                </div>
                <span>{formatDuration(customer.tiempoCobroMillis)}</span>
                {isAdmin && (
                  <RowActions
                    onDelete={() => removeCustomer(customer.id)}
                    onEdit={() => editCustomer(customer)}
                  />
                )}
              </div>
            ))}
            {customers.length === 0 && <EmptyLine text="Sin clientes registrados" />}
          </div>
        </section>
      </section>
    </section>
  );
}

function CashiersPage({ cashiers, isAdmin, onChange, setNotice }) {
  const [cashierName, setCashierName] = useState('');
  const [editingCashierId, setEditingCashierId] = useState('');

  async function handleCashierSubmit(event) {
    event.preventDefault();
    try {
      if (editingCashierId) {
        await updateCashier(editingCashierId, { nombre: cashierName });
      } else {
        await createCashier({ nombre: cashierName });
      }
      const wasEditing = Boolean(editingCashierId);
      cancelCashierEdit();
      setNotice(wasEditing ? 'Cajera actualizada' : 'Cajera creada');
      await onChange();
    } catch (exception) {
      setNotice(readError(exception, 'No fue posible guardar cajera'));
    }
  }

  function editCashier(cashier) {
    setEditingCashierId(cashier.id);
    setCashierName(cashier.nombre);
  }

  function cancelCashierEdit() {
    setEditingCashierId('');
    setCashierName('');
  }

  async function removeCashier(id) {
    try {
      await deleteCashier(id);
      if (editingCashierId === id) {
        cancelCashierEdit();
      }
      setNotice('Cajera eliminada');
      await onChange();
    } catch (exception) {
      setNotice(readError(exception, 'No fue posible eliminar cajera'));
    }
  }

  return (
    <section className="dashboard-grid">
      <div className="summary-strip">
        <Metric icon={<ShieldCheck size={20} />} label="Cajeras Registradas" value={cashiers.length} />
      </div>
      <section className="two-column">
        <FormPanel
          title={editingCashierId ? 'Editar cajera' : 'Nueva cajera'}
          disabled={!isAdmin}
          onSubmit={handleCashierSubmit}
          onCancel={editingCashierId ? cancelCashierEdit : null}
        >
          <Field label="Nombre" value={cashierName} onChange={setCashierName} />
        </FormPanel>
        
        <section className="panel">
          <div className="panel-title">
            <h2>Cajeras</h2>
            <span className="count-pill">{cashiers.length}</span>
          </div>
          <div className="list">
            {cashiers.map((cashier) => (
              <div className="list-row" key={cashier.id}>
                <div>
                  <strong>{cashier.nombre}</strong>
                  <span>{cashier.id}</span>
                </div>
                {isAdmin && (
                  <RowActions
                    onDelete={() => removeCashier(cashier.id)}
                    onEdit={() => editCashier(cashier)}
                  />
                )}
              </div>
            ))}
            {cashiers.length === 0 && <EmptyLine text="Sin cajeras registradas" />}
          </div>
        </section>
      </section>
    </section>
  );
}

function ReportsPage({ setNotice }) {
  const [reports, setReports] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    getSimulationReport()
      .then(setReports)
      .catch((err) => setNotice(readError(err, 'No se pudo cargar el reporte')))
      .finally(() => setLoading(false));
  }, [setNotice]);

  if (loading) {
    return <div className="panel"><Loader2 className="spin" /> Cargando reportes...</div>;
  }

  const totalVentas = reports.reduce((total, report) => total + Number(report.total), 0);
  const tiempoTotalCobro = reports.reduce(
    (total, report) => total + Number(report.tiempoTotalMillis),
    0,
  );

  return (
    <section className="dashboard-grid">
      <div className="summary-strip">
        <Metric icon={<ClipboardList size={20} />} label="Compras cobradas" value={reports.length} />
        <Metric icon={<Banknote size={20} />} label="Total vendido" value={currency(totalVentas)} />
        <Metric icon={<ScanBarcode size={20} />} label="Tiempo total" value={formatDuration(tiempoTotalCobro)} />
      </div>
      <section className="panel wide-panel">
        <div className="panel-title">
          <div>
            <h2>Reportes de Ventas Finalizadas</h2>
            <p>Historial de cobros completados</p>
          </div>
          <span className="count-pill">{reports.length}</span>
        </div>

        <div style={{ display: 'flex', flexDirection: 'column', gap: '16px' }}>
          {reports.length === 0 ? (
            <EmptyLine text="Aún no hay ventas finalizadas en la simulación" />
          ) : (
            reports.map((report) => (
              <article key={report.id} style={{ border: '1px solid #eaeaea', borderRadius: '8px', padding: '16px' }}>
                <div style={{ display: 'flex', justifyContent: 'space-between', borderBottom: '1px solid #eaeaea', paddingBottom: '12px', marginBottom: '12px' }}>
                  <div>
                    <h3 style={{ margin: 0 }}>Cliente: {report.clienteNombre}</h3>
                    <span style={{ fontSize: '13px', color: '#666' }}>Atendido por: {report.cajeraNombre}</span>
                  </div>
                  <div style={{ textAlign: 'right' }}>
                    <strong style={{ display: 'block', fontSize: '18px', color: 'var(--primary)' }}>{currency(report.total)}</strong>
                    <span style={{ fontSize: '13px', color: '#666' }}>Tiempo total: {formatDuration(report.tiempoTotalMillis)}</span>
                  </div>
                </div>

                <h4 style={{ margin: '0 0 8px 0', fontSize: '14px' }}>Detalle de productos</h4>
                <ul style={{ margin: 0, padding: 0, listStyle: 'none', display: 'flex', flexDirection: 'column', gap: '6px' }}>
                  {report.items?.map((item, idx) => (
                    <li key={idx} style={{ display: 'flex', justifyContent: 'space-between', fontSize: '13px' }}>
                      <span>{item.cantidad}x {item.producto.nombre}</span>
                      <div style={{ display: 'flex', gap: '16px', color: '#666' }}>
                        <span>{formatDuration(item.tiempoCobroMillisItem)}</span>
                        <strong style={{ color: '#333' }}>{currency(item.totalItem)}</strong>
                      </div>
                    </li>
                  ))}
                </ul>
              </article>
            ))
          )}
        </div>
      </section>
    </section>
  );
}

function FormPanel({ children, disabled, onCancel, onSubmit, title }) {
  return (
    <form className="panel form-panel" onSubmit={onSubmit}>
      <div className="panel-title">
        <h2>{title}</h2>
      </div>
      <fieldset disabled={disabled}>
        {children}
        <div className="button-row">
          <button className="primary-button" type="submit">
            <Plus size={18} />
            Guardar
          </button>
          {onCancel && (
            <button className="ghost-button" onClick={onCancel} type="button">
              <X size={18} />
              Cancelar
            </button>
          )}
        </div>
      </fieldset>
    </form>
  );
}

function Field({ label, onChange, type = 'text', value }) {
  return (
    <label>
      {label}
      <input type={type} value={value} onChange={(event) => onChange(event.target.value)} />
    </label>
  );
}

function ProductPicker({ onChange, products, selectedItems }) {
  function handleQuantityChange(id, value) {
    if (value === '') {
      onChange({ ...selectedItems, [id]: '' });
      return;
    }

    const num = Math.max(0, Number(value));
    if (Number.isNaN(num)) {
      return;
    }

    if (num === 0) {
      const newItems = { ...selectedItems };
      delete newItems[id];
      onChange(newItems);
      return;
    }

    onChange({ ...selectedItems, [id]: num });
  }

  const selectedCount = Object.values(selectedItems).filter((cantidad) => Number(cantidad) > 0).length;

  return (
    <div className="picker">
      <div className="selected-customer-summary">
        <div>
          <span>Productos seleccionados</span>
          <strong>{selectedCount}</strong>
        </div>
      </div>
      {products.map((product) => {
        return (
          <div className="check-row" key={product.id} style={{ display: 'flex', alignItems: 'center', gap: '8px' }}>
            <div style={{ flex: 1, display: 'grid', gap: '4px' }}>
              <strong>{product.nombre}</strong>
              <span style={{ color: '#6c7881', fontSize: '0.84rem' }}>
                {currency(product.precio)} · {formatDuration(product.tiempoCobroMillis)}
              </span>
            </div>
            <label style={{ width: '96px' }}>
              Cantidad
              <input
                type="number"
                min="0"
                inputMode="numeric"
                value={selectedItems[product.id] ?? 0}
                onChange={(e) => handleQuantityChange(product.id, e.target.value)}
                onFocus={(e) => e.target.select()}
              />
            </label>
          </div>
        );
      })}
      {products.length === 0 && <EmptyLine text="Crea productos antes de registrar clientes" />}
    </div>
  );
}

function RowActions({ onDelete, onEdit }) {
  return (
    <div className="row-actions">
      <button className="small-button" onClick={onEdit} title="Editar" type="button">
        <Pencil size={16} />
      </button>
      <button className="small-danger-button" onClick={onDelete} title="Eliminar" type="button">
        <Trash2 size={16} />
      </button>
    </div>
  );
}

function EntityList({ emptyText, items, title }) {
  return (
    <section className="panel">
      <div className="panel-title">
        <h2>{title}</h2>
        <span className="count-pill">{items.length}</span>
      </div>
      <div className="list">
        {items.map((item) => (
          <div className="list-row" key={item.id}>
            <div>
              <strong>{item.nombre}</strong>
              {'total' in item && <span>{currency(item.total)}</span>}
            </div>
            {'tiempoCobroMillis' in item && <span>{formatDuration(item.tiempoCobroMillis)}</span>}
          </div>
        ))}
        {items.length === 0 && <EmptyLine text={emptyText} />}
      </div>
    </section>
  );
}

function Metric({ icon, label, value }) {
  return (
    <div className="metric">
      {icon}
      <div>
        <span>{label}</span>
        <strong>{value}</strong>
      </div>
    </div>
  );
}

function CashierProgress({ cashier, customers }) {
  const isBusy = cashier.estado === 'COBRANDO';
  
  const currentCustomer = cashier.clienteActualId 
    ? customers.find(c => c.id === cashier.clienteActualId) 
    : null;

  // Render a visual list of scanned items
  let processedCount = cashier.itemsProcesadosCliente || 0;
  const totalItemsCount = cashier.itemsTotalesCliente || 0;
  
  return (
    <article className="cashier-card" style={{ display: 'flex', flexDirection: 'column', gap: '12px' }}>
      <div style={{ display: 'flex', alignItems: 'center', gap: '12px' }}>
        <div className="cashier-icon">
          {isBusy ? <Loader2 className="spin" size={24} /> : <Banknote size={24} />}
        </div>
        <div>
          <h3>{cashier.cajeraNombre}</h3>
          <p>{cashier.estado}</p>
        </div>
      </div>
      
      <div className="cashier-meta">
        <strong>{cashier.clientesAtendidos} atendidos</strong>
      </div>

      {isBusy && currentCustomer && (
        <div style={{ background: '#f5f5f5', padding: '12px', borderRadius: '8px', fontSize: '13px' }}>
          <strong style={{ display: 'block', marginBottom: '8px' }}>Atendiendo a: {currentCustomer.nombre}</strong>
          
          <div style={{ height: '6px', background: '#e0e0e0', borderRadius: '3px', marginBottom: '8px', overflow: 'hidden' }}>
             <div style={{ height: '100%', width: `${(processedCount / Math.max(1, totalItemsCount)) * 100}%`, background: 'var(--primary)', transition: 'width 0.3s ease' }} />
          </div>
          <span style={{ fontSize: '12px', color: '#666' }}>{processedCount} de {totalItemsCount} ítems procesados</span>
          
          <ul style={{ listStyle: 'none', padding: 0, margin: '8px 0 0 0', display: 'flex', flexDirection: 'column', gap: '4px' }}>
            {currentCustomer.items?.map((item, index) => {
               // Calculate how many of this specific item have been processed
               let itemStatusText = '';
               let itemColor = '#333';
               
               if (processedCount >= item.cantidad) {
                 itemStatusText = `(x${item.cantidad}) - OK`;
                 itemColor = '#4caf50'; // Green
                 processedCount -= item.cantidad;
               } else if (processedCount > 0) {
                 itemStatusText = `(x${item.cantidad}) - Cobrando (${processedCount}/${item.cantidad})`;
                 itemColor = '#f57c00'; // Orange
                 processedCount = 0;
               } else {
                 itemStatusText = `(x${item.cantidad}) - En espera`;
                 itemColor = '#9e9e9e'; // Gray
               }
               
               return (
                 <li key={index} style={{ color: itemColor, display: 'flex', justifyContent: 'space-between' }}>
                    <span>{item.producto.nombre}</span>
                    <span>{itemStatusText}</span>
                 </li>
               );
            })}
          </ul>
        </div>
      )}
    </article>
  );
}

function EmptyLine({ text }) {
  return <div className="empty-line">{text}</div>;
}

function customerItemsToMap(customer) {
  if (!customer?.items) {
    return {};
  }
  return customer.items.reduce(
    (items, item) => ({
      ...items,
      [item.producto.id]: item.cantidad,
    }),
    {},
  );
}

function calculateSelectedItemsTotal(products, selectedItems) {
  return Object.entries(selectedItems).reduce((total, [productId, cantidad]) => {
    const product = products.find((current) => current.id === productId);
    return total + (product ? Number(product.precio) * Number(cantidad || 0) : 0);
  }, 0);
}

function calculateSelectedItemsTime(products, selectedItems) {
  return Object.entries(selectedItems).reduce((total, [productId, cantidad]) => {
    const product = products.find((current) => current.id === productId);
    return total + (product ? Number(product.tiempoCobroMillis) * Number(cantidad || 0) : 0);
  }, 0);
}

function secondsToMillis(value) {
  const seconds = Number(String(value).replace(',', '.'));
  return Math.max(1, Math.round((Number.isFinite(seconds) ? seconds : 0) * 1000));
}

function millisToSecondsInput(value) {
  const seconds = Number(value) / 1000;
  return Number.isInteger(seconds) ? String(seconds) : seconds.toFixed(2);
}

function formatDuration(milliseconds) {
  const totalSeconds = Math.max(0, Math.round(Number(milliseconds || 0) / 1000));
  if (totalSeconds < 60) {
    return `${totalSeconds} s`;
  }

  const minutes = Math.floor(totalSeconds / 60);
  const seconds = totalSeconds % 60;
  return seconds === 0 ? `${minutes} min` : `${minutes} min ${seconds} s`;
}

function readError(exception, fallback) {
  const message = exception?.response?.data?.messages?.[0] ?? exception?.message;
  return message ? `${fallback}: ${message}` : fallback;
}

function currency(value) {
  return new Intl.NumberFormat('es-CO', {
    currency: 'COP',
    maximumFractionDigits: 0,
    style: 'currency',
  }).format(Number(value));
}
