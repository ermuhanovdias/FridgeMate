// International format without + or spaces (matches Android strings.xml)
export const SUPPORT_WHATSAPP_PHONE = '77786274712';

export function buildWhatsAppSupportUrl(message) {
  const text = encodeURIComponent(message);
  return `https://wa.me/${SUPPORT_WHATSAPP_PHONE}?text=${text}`;
}
