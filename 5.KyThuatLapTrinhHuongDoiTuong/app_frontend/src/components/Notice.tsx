
export function Notice({
  error,
  success,
}: {
  error?: string;
  success?: string;
}) {
  if (!error && !success) return null;
  return (
    <p
      className={"notice " + (error ? "error" : "success")}
      role={error ? "alert" : "status"}
    >
      {error || success}
    </p>
  );
}
