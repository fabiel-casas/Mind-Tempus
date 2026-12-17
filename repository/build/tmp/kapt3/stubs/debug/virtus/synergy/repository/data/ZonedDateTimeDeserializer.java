package virtus.synergy.repository.data;

@kotlin.Metadata(mv = {2, 2, 0}, k = 1, xi = 48, d1 = {"\u0000&\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\u0018\u00002\u00020\u0001B\u001b\u0012\b\b\u0002\u0010\u0002\u001a\u00020\u0003\u0012\b\b\u0002\u0010\u0004\u001a\u00020\u0003\u00a2\u0006\u0004\b\u0005\u0010\u0006J\u0012\u0010\t\u001a\u0004\u0018\u00010\n2\b\u0010\u000b\u001a\u0004\u0018\u00010\fJ\u0012\u0010\r\u001a\u0004\u0018\u00010\f2\b\u0010\u000e\u001a\u0004\u0018\u00010\nR\u000e\u0010\u0004\u001a\u00020\u0003X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\bX\u0082\u0004\u00a2\u0006\u0002\n\u0000\u00a8\u0006\u000f"}, d2 = {"Lvirtus/synergy/repository/data/ZonedDateTimeDeserializer;", "", "writeZoneOffset", "Ljava/time/ZoneId;", "readZoneOffset", "<init>", "(Ljava/time/ZoneId;Ljava/time/ZoneId;)V", "writeDateTimeFormatter", "Ljava/time/format/DateTimeFormatter;", "write", "", "value", "Ljava/time/ZonedDateTime;", "read", "dateString", "repository_debug"})
public final class ZonedDateTimeDeserializer {
    @org.jetbrains.annotations.NotNull()
    private final java.time.ZoneId readZoneOffset = null;
    @org.jetbrains.annotations.NotNull()
    private final java.time.format.DateTimeFormatter writeDateTimeFormatter = null;
    
    public ZonedDateTimeDeserializer(@org.jetbrains.annotations.NotNull()
    java.time.ZoneId writeZoneOffset, @org.jetbrains.annotations.NotNull()
    java.time.ZoneId readZoneOffset) {
        super();
    }
    
    @org.jetbrains.annotations.Nullable()
    public final java.lang.String write(@org.jetbrains.annotations.Nullable()
    java.time.ZonedDateTime value) {
        return null;
    }
    
    @org.jetbrains.annotations.Nullable()
    public final java.time.ZonedDateTime read(@org.jetbrains.annotations.Nullable()
    java.lang.String dateString) {
        return null;
    }
    
    public ZonedDateTimeDeserializer() {
        super();
    }
}