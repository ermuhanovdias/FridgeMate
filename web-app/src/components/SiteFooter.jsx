import { useLocale } from '../context/LocaleContext';
import './SiteFooter.css';

export default function SiteFooter() {
  const { strings: s } = useLocale();

  return (
    <footer className="site-footer">
      <div className="site-container site-footer__inner">
        <div className="site-footer__brand">
          <span className="site-footer__logo">🍳 FridgeMate</span>
          <p>{s.tagline}</p>
        </div>
        <div className="site-footer__links">
          <a href="/app">{s.navHome}</a>
          <a href="/app/search">{s.navSearch}</a>
          <a href="/app/favorites">{s.navFavorites}</a>
          <a href="/app/shopping">{s.navShopping}</a>
        </div>
        <p className="site-footer__copy">© {new Date().getFullYear()} FridgeMate</p>
      </div>
    </footer>
  );
}
