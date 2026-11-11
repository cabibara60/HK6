export type Genre = { genreId: number; name: string };
export type Movie = {
  movieId: number;
  title: string;
  synopsis: string;
  releaseYear: number;
  durationSeconds: number;
  posterUrl: string;
  genres: Genre[];
};
export type MoviePage = { items: Movie[]; page: number; size: number; totalElements: number };
export type PlaybackStatus = 'CREATED' | 'PLAYING' | 'PAUSED' | 'ENDED' | 'FAILED';
export type PlaybackStart = {
  sessionId: string;
  playbackKey: string;
  mediaUrl: string;
  durationSeconds: number;
  status: PlaybackStatus;
};
export type PlaybackState = {
  sessionId: string;
  status: PlaybackStatus;
  positionSeconds: number;
  lastEventSeq: number;
  durationSeconds: number;
};
export type PlaybackEvent = 'PLAY' | 'PAUSE' | 'SEEK' | 'ENDED' | 'ERROR';
export class ApiError extends Error {
  constructor(
    public status: number,
    message: string,
  ) {
    super(message);
  }
}
export async function api<T>(path: string, options: RequestInit = {}): Promise<T> {
  const res = await fetch('/api' + path, {
    ...options,
    headers: { 'Content-Type': 'application/json', ...options.headers },
  });
  if (!res.ok) {
    const body = await res.json().catch(() => ({}));
    throw new ApiError(res.status, body.message || 'Không kết nối được máy chủ.');
  }
  return res.json();
}
