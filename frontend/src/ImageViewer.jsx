// =====================================================================
// ImageViewer.jsx : 사진 크게 보기 (어두운 바탕 위에 사진 하나)
// [추가]2026.12.29권성애 20-②
//   바탕 · [✕ 닫기] · Esc 키로 닫힘 / 사진을 눌러도 안 닫힘
// =====================================================================
import { useEffect } from 'react'

export default function ImageViewer({ src, onClose }) {
  // Esc 키로 닫기 (PC)
  useEffect(() => {
    function onKey(e) {
      if (e.key === 'Escape') onClose()
    }
    window.addEventListener('keydown', onKey)
    return () => window.removeEventListener('keydown', onKey)
  }, [onClose])

  return (
    <div className="image-viewer" onClick={onClose}>
      <img src={src} alt="첨부 사진" onClick={(e) => e.stopPropagation()} />
      <button type="button" className="image-viewer-close" onClick={onClose}>✕ 닫기</button>
    </div>
  )
}
