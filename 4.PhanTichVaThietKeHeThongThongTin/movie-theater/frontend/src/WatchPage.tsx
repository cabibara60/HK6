import { useEffect, useRef, useState } from 'react';
import {
  api,
  ApiError,
  type Movie,
  type PlaybackEvent,
  type PlaybackStart,
  type PlaybackState,
} from './api';
const labels = {
  CREATED: 'Sẵn sàng',
  PLAYING: 'Đang phát',
  PAUSED: 'Tạm dừng',
  ENDED: 'Đã xem xong',
  FAILED: 'Lỗi nguồn phát',
};
export default function WatchPage({ movie, onBack }: { movie: Movie; onBack: () => void }) {
  const [session, setSession] = useState<PlaybackStart | null>(null),
    [state, setState] = useState('Đang mở phim…'),
    [error, setError] = useState(''),
    [syncError, setSyncError] = useState(''),
    [attempt, setAttempt] = useState(0);
  const sequence = useRef(0),
    queue = useRef<Promise<void>>(Promise.resolve()),
    generation = useRef(0),
    video = useRef<HTMLVideoElement>(null),
    lastSecond = useRef(-1),
    opened = useRef(false);
  useEffect(() => {
    const current = ++generation.current;
    let cancelled = false;
    setSession(null);
    setError('');
    setSyncError('');
    setState('Đang mở phim…');
    sequence.current = 0;
    queue.current = Promise.resolve();
    opened.current = false;
    lastSecond.current = -1;
    api<PlaybackStart>(`/movies/${movie.movieId}/playback`, { method: 'POST' })
      .then((s) => {
        if (!cancelled && generation.current === current) {
          setSession(s);
          setState(labels[s.status]);
        }
      })
      .catch((e) => {
        if (!cancelled) {
          setError(e.message);
          setState('Không mở được phim');
        }
      });
    return () => {
      cancelled = true;
      generation.current++;
    };
  }, [movie.movieId, attempt]);
  function send(event: PlaybackEvent) {
    const el = video.current;
    if (!session || !el) return;
    if (event === 'PAUSE' && (!opened.current || el.ended || el.error)) return;
    if (event === 'PLAY' && state === 'Đã xem xong') {
      setAttempt((a) => a + 1);
      return;
    }
    if (event === 'PLAY') opened.current = true;
    const current = generation.current,
      positionSeconds = Math.min(
        session.durationSeconds,
        Math.max(0, Math.floor(el.currentTime || 0)),
      ),
      eventSeq = ++sequence.current;
    const headers = { 'X-Playback-Key': session.playbackKey };
    queue.current = queue.current.then(async () => {
      if (generation.current !== current) return;
      try {
        const s = await api<PlaybackState>(`/playback/${session.sessionId}/state`, {
          method: 'PUT',
          headers,
          body: JSON.stringify({ event, positionSeconds, eventSeq }),
        });
        if (generation.current === current) {
          setState(labels[s.status]);
          setSyncError('');
        }
      } catch (e) {
        if (generation.current !== current) return;
        setSyncError(e instanceof Error ? e.message : 'Chưa lưu được trạng thái xem.');
        if (e instanceof ApiError && e.status === 409) {
          try {
            const s = await api<PlaybackState>(`/playback/${session.sessionId}`, { headers });
            if (generation.current === current) {
              sequence.current = Math.max(sequence.current, s.lastEventSeq);
              setState(labels[s.status]);
            }
          } catch {}
        }
      }
    });
  }
  return (
    <main className="watch-page page-width">
      <button className="back-button" onClick={onBack}>
        ← Quay lại danh sách phim
      </button>
      <div className="player-shell">
        {session && !error ? (
          <video
            key={session.sessionId}
            ref={video}
            src={session.mediaUrl}
            controls
            playsInline
            preload="metadata"
            poster={movie.posterUrl}
            aria-label={`Xem phim ${movie.title}`}
            onPlay={() => send('PLAY')}
            onPause={() => send('PAUSE')}
            onSeeked={() => send('SEEK')}
            onTimeUpdate={() => {
              const s = Math.floor(video.current?.currentTime || 0);
              if (s > 0 && s % 5 === 0 && s !== lastSecond.current) {
                lastSecond.current = s;
                send('SEEK');
              }
            }}
            onEnded={() => send('ENDED')}
            onError={() => {
              send('ERROR');
              setError('Không tải được video. Kiểm tra kết nối rồi thử lại.');
            }}
          />
        ) : (
          <div className="player-message">
            <span className="big-play">▶</span>
            <p>{error || 'Đang chuẩn bị video…'}</p>
            {error && (
              <button className="primary" onClick={() => setAttempt((a) => a + 1)}>
                Thử lại
              </button>
            )}
          </div>
        )}
      </div>
      <div className="watch-info">
        <div>
          <div className="eyebrow">ĐANG XEM</div>
          <h1>{movie.title}</h1>
          <p className="movie-meta">
            {movie.releaseYear} <span>•</span> {movie.genres.map((g) => g.name).join(' / ')}{' '}
            <span>•</span> 30 giây
          </p>
          <p>{movie.synopsis}</p>
          <p className="demo-note">
            Các phim trong danh mục dùng chung một video minh họa 30 giây.
          </p>
        </div>
        <div className="playback-status" aria-live="polite">
          <span className="status-dot" />
          {state}
          {state === 'Đã xem xong' && (
            <button className="secondary" onClick={() => setAttempt((a) => a + 1)}>
              Xem lại
            </button>
          )}
        </div>
      </div>
      {syncError && (
        <p className="notice" role="status">
          Video vẫn có thể phát. {syncError}
        </p>
      )}
    </main>
  );
}
