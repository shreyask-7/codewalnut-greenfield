import { useEffect, useState } from 'react';
import 'bootstrap/dist/css/bootstrap.min.css';
import { canGoNext, getNextPage } from './pagination';

const PAGE_SIZE = 2;

const categories = [
  { value: '', label: 'All Categories' },
  { value: 'TOOLS', label: 'Tools' },
  { value: 'OFFICE', label: 'Office' },
  { value: 'ELECTRONICS', label: 'Electronics' },
];

const formatPrice = (priceCents) =>
    new Intl.NumberFormat('en-US', {
      style: 'currency',
      currency: 'USD',
    }).format(priceCents / 100);

function App() {
  const [query, setQuery] = useState('');
  const [search, setSearch] = useState({
    q: '',
    category: '',
    page: 0,
  });

  const {
    q: debouncedQuery,
    category,
    page,
  } = search;

  const [data, setData] = useState({
    items: [],
    total: 0,
    totalPages: 0,
  });

  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    if (query === debouncedQuery) {
      return;
    }

    const timer = setTimeout(() => {
      setSearch(prev => {
        if (prev.q === query) {
          return prev;
        }

        return {
          ...prev,
          q: query,
          page: 0,
        };
      });
    }, 300);

    return () => clearTimeout(timer);
  }, [query, debouncedQuery]);

  useEffect(() => {
    const controller = new AbortController();
    let active = true;

    async function fetchProducts() {
      setLoading(true);
      setError('');
      setData({
        items: [],
        total: 0,
        totalPages: 0,
      });

      const params = new URLSearchParams({
        q: debouncedQuery,
        category,
        page: String(page),
        size: String(PAGE_SIZE),
      });

      try {
        const response = await fetch(
            `/api/products/search?${params}`,
            { signal: controller.signal }
        );

        if (!response.ok) {
          throw new Error(
              `Search failed (HTTP ${response.status})`
          );
        }

        const result = await response.json();

        if (active) {
          setData(result);
        }
      } catch (err) {
        if (active && err.name !== 'AbortError') {
          setError(err.message);
        }
      } finally {
        if (active) {
          setLoading(false);
        }
      }
    }

    fetchProducts();

    return () => {
      active = false;
      controller.abort();
    };
  }, [debouncedQuery, category, page]);

  function handleQueryChange(event) {
    setQuery(event.target.value);
  }

  function handleCategoryChange(event) {
    const selectedCategory = event.target.value;

    setSearch(prev => ({
      ...prev,
      q: query,
      category: selectedCategory,
      page: 0,
    }));
  }

  const waitingForDebounce = query !== debouncedQuery;
  const busy = loading || waitingForDebounce;

  return (
      <main className="container py-5" style={{ maxWidth: 1000 }}>
        <header className="mb-4">
          <h1 className="fw-bold">SearchHub</h1>
          <p className="text-secondary">
            Product Catalog Search
          </p>
        </header>

        <section className="card shadow-sm p-4 mb-4">
          <div className="row g-3">
            <div className="col-md-8">
              <label htmlFor="search" className="form-label">
                Search by product name
              </label>
              <input
                  id="search"
                  className="form-control"
                  type="text"
                  value={query}
                  onChange={handleQueryChange}
                  maxLength={80}
                  placeholder="e.g. Alpha"
              />
            </div>

            <div className="col-md-4">
              <label htmlFor="category" className="form-label">
                Category
              </label>
              <select
                  id="category"
                  className="form-select"
                  value={category}
                  onChange={handleCategoryChange}
              >
                {categories.map((item) => (
                    <option key={item.value} value={item.value}>
                      {item.label}
                    </option>
                ))}
              </select>
            </div>
          </div>
        </section>

        <section className="card shadow-sm p-4">
          <div className="d-flex justify-content-between mb-3">
            <h2 className="h5 mb-0">Products</h2>
            <span className="text-secondary">
            {busy
                ? 'Searching...'
                : error
                    ? 'Search failed'
                    : `${data.total} results`}
          </span>
          </div>

          {!busy && error && (
              <div className="alert alert-danger" role="alert">
                {error}
              </div>
          )}

          {busy && (
              <p className="text-secondary" role="status">
                Loading products...
              </p>
          )}

          {!busy && !error && data.items.length === 0 && (
              <p className="text-secondary">
                No matching products found.
              </p>
          )}

          {!busy && !error && data.items.length > 0 && (
              <div className="table-responsive">
                <table className="table table-hover align-middle">
                  <thead>
                  <tr>
                    <th>Product</th>
                    <th>Category</th>
                    <th className="text-end">Price</th>
                  </tr>
                  </thead>
                  <tbody>
                  {data.items.map((product) => (
                      <tr key={product.id}>
                        <td>{product.name}</td>
                        <td>{product.category}</td>
                        <td className="text-end">
                          {formatPrice(product.priceCents)}
                        </td>
                      </tr>
                  ))}
                  </tbody>
                </table>
              </div>
          )}

          {!error && (
              <div className="d-flex justify-content-between align-items-center mt-3">
                <button
                    className="btn btn-outline-primary"
                    disabled={busy || page === 0}
                    onClick={() =>
                        setSearch(prev => ({
                          ...prev,
                          page: Math.max(0, prev.page - 1),
                        }))
                    }
                >
                  Previous
                </button>

                <span className="text-secondary">
              Page {page + 1} of {Math.max(data.totalPages, 1)}
            </span>

                <button
                    className="btn btn-outline-primary"
                    disabled={
                        busy ||
                        !!error ||
                        !canGoNext(page, data.totalPages)
                    }
                    onClick={() =>
                        setSearch(prev => ({
                          ...prev,
                          page: getNextPage(
                              prev.page,
                              data.totalPages
                          ),
                        }))
                    }
                >
                  Next
                </button>
              </div>
          )}
        </section>
      </main>
  );
}

export default App;