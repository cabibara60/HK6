import { useEffect, useRef, useState, type FormEvent } from 'react';
import { api, type Genre, type Movie, type MoviePage } from './api';
import Header from './Header';
import WatchPage from './WatchPage';
type Filter = { keyword: string; genreId: string; year: string; page: number };
const empty: Filter = { keyword: '', genreId: '', year: '', page: 0 };
export default function SearchPage() {
  const [genres, setGenres] = useState<Genre[]>([]),
    [draft, setDraft] = useState(empty),
    [filter, setFilter] = useState(empty),
    [data, setData] = useState<MoviePage | null>(null),
    [loading, setLoading] = useState(true),
    [error, setError] = useState(''),
    [selected, setSelected] = useState<Movie | null>(null),
    [retry, setRetry] = useState(0);
  const section = useRef<HTMLElement>(null);
  useEffect(() => {
    const abort = new AbortController();
    api<Genre[]>('/genres', { signal: abort.signal })
      .then(setGenres)
      .catch((e) => {
        if (e.name !== 'AbortError') setError(e.message);
      });
    return () => abort.abort();
  }, [retry]);
  useEffect(() => {
    const abort = new AbortController();
    setLoading(true);
    setError('');
    const params = new URLSearchParams({ page: String(filter.page), size: '6' });
    for (const key of ['keyword', 'genreId', 'year'] as const)
      if (filter[key]) params.set(key, filter[key]);
    api<MoviePage>('/movies?' + params, { signal: abort.signal })
      .then(setData)
      .catch((e) => {
        if (e.name !== 'AbortError') setError(e.message);
      })
      .finally(() => {
        if (!abort.signal.aborted) setLoading(false);
      });
    return () => abort.abort();
  }, [filter, retry]);
  function home() {
    setSelected(null);
    setDraft(empty);
    setFilter({ ...empty });
    window.scrollTo({ top: 0 });
  }
  function submit(e: FormEvent) {
    e.preventDefault();
    setFilter({ ...draft, keyword: draft.keyword.trim(), page: 0 });
  }
  const filtered = !!(filter.keyword || filter.genreId || filter.year),
    pages = Math.ceil((data?.totalElements || 0) / 6);
  const featured = !filtered && filter.page === 0 && !loading && !error ? data?.items[0] : null;
  return (
    <>
      <Header
        search={draft.keyword}
        onSearchChange={(keyword) => setDraft({ ...draft, keyword })}
        onHome={home}
        onSearch={(keyword) => {
          setSelected(null);
          const next = { ...draft, keyword, page: 0 };
          setDraft(next);
          setFilter(next);
          setTimeout(() => section.current?.scrollIntoView({ behavior: 'smooth' }), 0);
        }}
      />
      {selected ? (
        <WatchPage key={selected.movieId} movie={selected} onBack={() => setSelected(null)} />
      ) : (
        <>
          {featured && <section className="hero" aria-label="Phim nổi bật">
            <img className="hero-backdrop" src={featured.posterUrl} alt="" />
            <div className="hero-content page-width">
              <p className="eyebrow">PHIM NỔI BẬT</p>
              <h1>{featured.title}</h1>
              <div className="hero-meta">
                <span className="quality-tag">HD</span>
                <span>{featured.releaseYear}</span>
                <span>{featured.durationSeconds} giây</span>
              </div>
              <div className="hero-genres">{featured.genres.map((genre) => <span key={genre.genreId}>{genre.name}</span>)}</div>
              <p className="hero-synopsis">{featured.synopsis}</p>
              <button
                className="hero-play"
                aria-label={`Xem phim nổi bật ${featured.title}`}
                onClick={() => { setSelected(featured); window.scrollTo({ top: 0 }); }}
              >
                <span aria-hidden="true">▶</span>
              </button>
            </div>
          </section>}
          <main className="page-width">
            <section ref={section} className="catalog" id="catalog">
              <div className="section-heading">
                <div>
                  <p className="eyebrow">DÀNH CHO BẠN</p>
                  <h2>{filtered ? 'Kết quả tìm kiếm' : 'Khám phá phim'}</h2>
                </div>
                <span className="result-count" aria-live="polite">
                  {loading ? 'Đang tải…' : `${data?.totalElements || 0} phim`}
                </span>
              </div>
              <form className="filters" onSubmit={submit}>
                <label>
                  Thể loại
                  <select
                    value={draft.genreId}
                    onChange={(e) => setDraft({ ...draft, genreId: e.target.value })}
                  >
                    <option value="">Tất cả thể loại</option>
                    {genres.map((g) => (
                      <option key={g.genreId} value={g.genreId}>
                        {g.name}
                      </option>
                    ))}
                  </select>
                </label>
                <label>
                  Năm phát hành
                  <input
                    type="number"
                    min="1000"
                    max="9999"
                    value={draft.year}
                    onChange={(e) => setDraft({ ...draft, year: e.target.value })}
                    placeholder="Tất cả năm"
                  />
                </label>
                <button className="primary" disabled={loading}>
                  Áp dụng bộ lọc
                </button>
                {filtered && (
                  <button
                    type="button"
                    className="reset-filter"
                    onClick={() => {
                      setDraft(empty);
                      setFilter({ ...empty });
                    }}
                  >
                    Xóa bộ lọc
                  </button>
                )}
              </form>
              {error ? (
                <div className="empty-state" role="alert">
                  <h3>Chưa tải được danh sách phim</h3>
                  <p>{error}</p>
                  <button className="secondary" onClick={() => setRetry((v) => v + 1)}>
                    Thử lại
                  </button>
                </div>
              ) : loading ? (
                <div className="loading-state" role="status">
                  Đang tìm những bộ phim dành cho bạn…
                </div>
              ) : data?.items.length ? (
                <>
                  <div className="movie-grid">
                    {data.items.map((movie) => (
                      <button
                        className="movie-card"
                        key={movie.movieId}
                        onClick={() => {
                          setSelected(movie);
                          window.scrollTo({ top: 0 });
                        }}
                        aria-label={`Xem phim ${movie.title}`}
                      >
                        <div className="poster-wrap">
                          <img src={movie.posterUrl} alt="" loading="lazy" />
                          <span className="poster-badge">HD · DEMO</span>
                          <span className="card-play">▶</span>
                          <span className="poster-bottom">{movie.genres[0]?.name}</span>
                        </div>
                        <h3>{movie.title}</h3>
                        <p>
                          {movie.releaseYear}
                          <span>•</span>30 giây
                        </p>
                      </button>
                    ))}
                  </div>
                  <nav className="pagination" aria-label="Phân trang">
                    <button
                      disabled={filter.page === 0}
                      onClick={() => setFilter({ ...filter, page: filter.page - 1 })}
                    >
                      ← Trước
                    </button>
                    <span>
                      Trang {filter.page + 1} / {pages}
                    </span>
                    <button
                      disabled={filter.page + 1 >= pages}
                      onClick={() => setFilter({ ...filter, page: filter.page + 1 })}
                    >
                      Sau →
                    </button>
                  </nav>
                </>
              ) : (
                <div className="empty-state">
                  <span className="empty-symbol">⌕</span>
                  <h3>Chưa tìm thấy phim phù hợp</h3>
                  <p>Thử tên phim khác hoặc bỏ bớt bộ lọc nhé.</p>
                </div>
              )}
            </section>
          </main>
        </>
      )}
      <footer className="page-width">
        <span className="footer-brand">
          Rổ Phim<span> · </span>Bản demo học tập
        </span>
        <span>Nguyễn Đức Anh · K24DTCN115</span>
        <p>
          Giao diện điều chỉnh từ truong210120/rophim. Danh mục hư cấu, một video minh họa tự tạo.
        </p>
      </footer>
    </>
  );
}
