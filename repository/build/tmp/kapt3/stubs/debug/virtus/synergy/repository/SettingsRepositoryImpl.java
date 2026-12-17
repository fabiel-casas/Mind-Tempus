package virtus.synergy.repository;

@kotlin.Metadata(mv = {2, 2, 0}, k = 1, xi = 48, d1 = {"\u00004\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0005\u0018\u0000 \u00152\u00020\u0001:\u0001\u0015B\u0019\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\b\b\u0002\u0010\u0004\u001a\u00020\u0005\u00a2\u0006\u0004\b\u0006\u0010\u0007J\u0016\u0010\n\u001a\u00020\u000b2\u0006\u0010\f\u001a\u00020\rH\u0096@\u00a2\u0006\u0002\u0010\u000eJ\u0016\u0010\u000f\u001a\u00020\u000b2\u0006\u0010\f\u001a\u00020\rH\u0096@\u00a2\u0006\u0002\u0010\u000eJ\u000e\u0010\u0010\u001a\u00020\u0011H\u0096@\u00a2\u0006\u0002\u0010\u0012J\b\u0010\u0013\u001a\u00020\rH\u0016J\b\u0010\u0014\u001a\u00020\rH\u0016R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0004\u001a\u00020\u0005X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\tX\u0082\u0004\u00a2\u0006\u0002\n\u0000\u00a8\u0006\u0016"}, d2 = {"Lvirtus/synergy/repository/SettingsRepositoryImpl;", "Lvirtus/synergy/repository/SettingsRepository;", "sharedPreferences", "Landroid/content/SharedPreferences;", "clock", "Ljava/time/Clock;", "<init>", "(Landroid/content/SharedPreferences;Ljava/time/Clock;)V", "deserializer", "Lvirtus/synergy/repository/data/ZonedDateTimeDeserializer;", "saveNotificationTime", "", "hour", "Ljava/time/ZonedDateTime;", "(Ljava/time/ZonedDateTime;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "saveEmojiTime", "getSettings", "Lvirtus/synergy/repository/model/SettingsPreferences;", "(Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "getNotificationTime", "getEmojiTime", "Companion", "repository_debug"})
public final class SettingsRepositoryImpl implements virtus.synergy.repository.SettingsRepository {
    @org.jetbrains.annotations.NotNull()
    private final android.content.SharedPreferences sharedPreferences = null;
    @org.jetbrains.annotations.NotNull()
    private final java.time.Clock clock = null;
    @org.jetbrains.annotations.NotNull()
    private final virtus.synergy.repository.data.ZonedDateTimeDeserializer deserializer = null;
    @org.jetbrains.annotations.NotNull()
    public static final java.lang.String KEY_NOTIFICATION_TIME = "notification_time";
    @org.jetbrains.annotations.NotNull()
    public static final java.lang.String KEY_EMOJI_TIME = "emoji_time";
    @org.jetbrains.annotations.NotNull()
    public static final virtus.synergy.repository.SettingsRepositoryImpl.Companion Companion = null;
    
    public SettingsRepositoryImpl(@org.jetbrains.annotations.NotNull()
    android.content.SharedPreferences sharedPreferences, @org.jetbrains.annotations.NotNull()
    java.time.Clock clock) {
        super();
    }
    
    @java.lang.Override()
    @org.jetbrains.annotations.Nullable()
    public java.lang.Object saveNotificationTime(@org.jetbrains.annotations.NotNull()
    java.time.ZonedDateTime hour, @org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super kotlin.Unit> $completion) {
        return null;
    }
    
    @java.lang.Override()
    @org.jetbrains.annotations.Nullable()
    public java.lang.Object saveEmojiTime(@org.jetbrains.annotations.NotNull()
    java.time.ZonedDateTime hour, @org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super kotlin.Unit> $completion) {
        return null;
    }
    
    @java.lang.Override()
    @org.jetbrains.annotations.Nullable()
    public java.lang.Object getSettings(@org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super virtus.synergy.repository.model.SettingsPreferences> $completion) {
        return null;
    }
    
    @java.lang.Override()
    @org.jetbrains.annotations.NotNull()
    public java.time.ZonedDateTime getNotificationTime() {
        return null;
    }
    
    @java.lang.Override()
    @org.jetbrains.annotations.NotNull()
    public java.time.ZonedDateTime getEmojiTime() {
        return null;
    }
    
    @kotlin.Metadata(mv = {2, 2, 0}, k = 1, xi = 48, d1 = {"\u0000\u0014\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0003\n\u0002\u0010\u000e\n\u0002\b\u0002\b\u0086\u0003\u0018\u00002\u00020\u0001B\t\b\u0002\u00a2\u0006\u0004\b\u0002\u0010\u0003R\u000e\u0010\u0004\u001a\u00020\u0005X\u0086T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0005X\u0086T\u00a2\u0006\u0002\n\u0000\u00a8\u0006\u0007"}, d2 = {"Lvirtus/synergy/repository/SettingsRepositoryImpl$Companion;", "", "<init>", "()V", "KEY_NOTIFICATION_TIME", "", "KEY_EMOJI_TIME", "repository_debug"})
    public static final class Companion {
        
        private Companion() {
            super();
        }
    }
}