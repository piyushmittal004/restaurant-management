import { Toaster as Sonner } from "sonner";

export function Toaster() {
  return (
    <Sonner
      position="top-center"
      richColors
      closeButton
      offset={12}
      toastOptions={{
        style: {
          fontFamily: '"Plus Jakarta Sans", "Noto Sans Devanagari", "Nirmala UI", sans-serif',
        },
      }}
    />
  );
}
