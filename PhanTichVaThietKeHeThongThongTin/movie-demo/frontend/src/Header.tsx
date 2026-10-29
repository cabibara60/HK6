// Adapted from truong210120/rophim, src/component/Header.tsx.
// Retains the scrolling header and search form; removes Next navigation and out-of-scope menus.
import { useEffect, useState, type FormEvent } from 'react';
export default function Header({
  search,
  onSearchChange,
  onSearch,
  onHome,
}: {
  search: string;
  onSearchChange: (keyword: string) => void;
  onSearch: (keyword: string) => void;
  onHome: () => void;
}) {
  const [scrolled, setScrolled] = useState(false);
  useEffect(() => {
    const handleScroll = () => setScrolled(window.scrollY > 0);
    window.addEventListener('scroll', handleScroll);
    return () => window.removeEventListener('scroll', handleScroll);
  }, []);
  const handleSubmit = (e: FormEvent) => {
    e.preventDefault();
    onSearch(search.trim());
  };
  return (
    <header className={`site-header ${scrolled ? 'scrolled' : ''}`}>
      <div className="header-inner">
        <button
          className="brand"
          onClick={() => {
            onHome();
          }}
          aria-label="Về danh sách phim"
        >
          <img className="brand-logo" src="/rophim-logo.svg" alt="Rổ Phim" />
        </button>
        <form className="header-search" onSubmit={handleSubmit}>
          <label className="sr-only" htmlFor="quick-search">
            Tìm tên phim
          </label>
          <input
            id="quick-search"
            value={search}
            onChange={(e) => onSearchChange(e.target.value)}
            placeholder="Tìm kiếm phim"
            maxLength={200}
          />
          <button aria-label="Tìm kiếm">⌕</button>
        </form>
        <button className="nav-link" onClick={onHome}>
          Khám phá phim
        </button>
      </div>
    </header>
  );
}
