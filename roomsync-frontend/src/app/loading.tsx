export default function Loading() {
  return (
    <div className="flex min-h-screen w-full flex-col p-4 md:p-8 space-y-4">
      <div className="flex items-center space-x-4">
        <div className="h-12 w-12 animate-pulse rounded-full bg-muted"></div>
        <div className="space-y-2">
          <div className="h-4 w-[250px] animate-pulse rounded bg-muted"></div>
          <div className="h-4 w-[200px] animate-pulse rounded bg-muted"></div>
        </div>
      </div>
      <div className="flex-1 space-y-4 pt-8">
        <div className="h-6 w-1/3 animate-pulse rounded bg-muted"></div>
        <div className="h-[200px] w-full animate-pulse rounded-lg bg-muted"></div>
        <div className="h-[200px] w-full animate-pulse rounded-lg bg-muted"></div>
      </div>
    </div>
  );
}
