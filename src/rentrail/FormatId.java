package rentrail;

public final class FormatId {

    public static final String PREFIX_KATEGORI = "KAT";
    public static final String PREFIX_BARANG = "BRG";
    public static final String PREFIX_PEMINJAM = "PMJ";
    public static final String PREFIX_PEMINJAMAN = "PNJ";
    public static final String PREFIX_DETAIL = "DTL";

    private FormatId() {
    }

    public static String format(String prefix, long id) {
        return String.format("%s-%03d", prefix, id);
    }

    public static int parseIntId(String value) {
        return (int) parseLongId(value);
    }

    public static long parseLongId(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("ID kosong.");
        }
        String trimmed = value.trim();
        int dash = trimmed.lastIndexOf('-');
        String numPart = (dash >= 0) ? trimmed.substring(dash + 1) : trimmed;
        return Long.parseLong(numPart);
    }
}
