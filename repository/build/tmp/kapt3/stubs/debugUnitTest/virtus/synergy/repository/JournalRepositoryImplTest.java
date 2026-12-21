package virtus.synergy.repository;

@kotlin.Metadata(mv = {2, 2, 0}, k = 1, xi = 48, d1 = {"\u0000 \n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0002\u0018\u0002\n\u0002\b\u0005\u0018\u00002\u00020\u0001:\u0001\rB\u0007\u00a2\u0006\u0004\b\u0002\u0010\u0003J\f\u0010\u0007\u001a\u00060\bj\u0002`\tH\u0007J\f\u0010\n\u001a\u00060\bj\u0002`\tH\u0007J\f\u0010\u000b\u001a\u00060\bj\u0002`\tH\u0007J\f\u0010\f\u001a\u00060\bj\u0002`\tH\u0007R\u0016\u0010\u0004\u001a\n \u0006*\u0004\u0018\u00010\u00050\u0005X\u0082\u0004\u00a2\u0006\u0002\n\u0000\u00a8\u0006\u000e"}, d2 = {"Lvirtus/synergy/repository/JournalRepositoryImplTest;", "", "<init>", "()V", "fixedClock", "Ljava/time/Clock;", "kotlin.jvm.PlatformType", "createAndUpdateEntryPersistsNoteAndUpdateTime", "", "Lkotlinx/coroutines/test/TestResult;", "getOrCreateEntryCreatesRowWhenMissing", "deleteEntryRemovesExistingRow", "updateNoteDocumentEncodesV1SchemaAndDecodesOnRead", "FakeJournalDao", "repository_debugUnitTest"})
public final class JournalRepositoryImplTest {
    private final java.time.Clock fixedClock = null;
    
    public JournalRepositoryImplTest() {
        super();
    }
    
    @org.junit.Test()
    public final void createAndUpdateEntryPersistsNoteAndUpdateTime() {
    }
    
    @org.junit.Test()
    public final void getOrCreateEntryCreatesRowWhenMissing() {
    }
    
    @org.junit.Test()
    public final void deleteEntryRemovesExistingRow() {
    }
    
    @org.junit.Test()
    public final void updateNoteDocumentEncodesV1SchemaAndDecodesOnRead() {
    }
    
    @kotlin.Metadata(mv = {2, 2, 0}, k = 1, xi = 48, d1 = {"\u00002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0010\u000e\n\u0002\b\u0004\b\u0002\u0018\u00002\u00020\u0001B\u0007\u00a2\u0006\u0004\b\u0002\u0010\u0003J\u0016\u0010\b\u001a\u00020\t2\u0006\u0010\n\u001a\u00020\u0007H\u0096@\u00a2\u0006\u0002\u0010\u000bJ\u0014\u0010\f\u001a\u000e\u0012\n\u0012\b\u0012\u0004\u0012\u00020\u00070\u00060\rH\u0016J\u0010\u0010\u000e\u001a\u0004\u0018\u00010\u0007H\u0096@\u00a2\u0006\u0002\u0010\u000fJ\u0018\u0010\u0010\u001a\u0004\u0018\u00010\u00072\u0006\u0010\u0011\u001a\u00020\u0012H\u0096@\u00a2\u0006\u0002\u0010\u0013J\u0016\u0010\u0014\u001a\u00020\t2\u0006\u0010\n\u001a\u00020\u0007H\u0096@\u00a2\u0006\u0002\u0010\u000bJ\u0016\u0010\u0015\u001a\u00020\t2\u0006\u0010\n\u001a\u00020\u0007H\u0096@\u00a2\u0006\u0002\u0010\u000bR\u001a\u0010\u0004\u001a\u000e\u0012\n\u0012\b\u0012\u0004\u0012\u00020\u00070\u00060\u0005X\u0082\u0004\u00a2\u0006\u0002\n\u0000\u00a8\u0006\u0016"}, d2 = {"Lvirtus/synergy/repository/JournalRepositoryImplTest$FakeJournalDao;", "Lvirtus/synergy/repository/data/db/JournalDao;", "<init>", "()V", "entries", "Lkotlinx/coroutines/flow/MutableStateFlow;", "", "Lvirtus/synergy/repository/data/tables/JournalEntryTable;", "createJournalEntry", "", "journalEntryTable", "(Lvirtus/synergy/repository/data/tables/JournalEntryTable;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "getJournalListFlow", "Lkotlinx/coroutines/flow/Flow;", "getLastJournalEntry", "(Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "getJournalBy", "journalId", "", "(Ljava/lang/String;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "deleteEmotion", "updateEmotion", "repository_debugUnitTest"})
    static final class FakeJournalDao implements virtus.synergy.repository.data.db.JournalDao {
        @org.jetbrains.annotations.NotNull()
        private final kotlinx.coroutines.flow.MutableStateFlow<java.util.List<virtus.synergy.repository.data.tables.JournalEntryTable>> entries = null;
        
        public FakeJournalDao() {
            super();
        }
        
        @java.lang.Override()
        @org.jetbrains.annotations.Nullable()
        public java.lang.Object createJournalEntry(@org.jetbrains.annotations.NotNull()
        virtus.synergy.repository.data.tables.JournalEntryTable journalEntryTable, @org.jetbrains.annotations.NotNull()
        kotlin.coroutines.Continuation<? super kotlin.Unit> $completion) {
            return null;
        }
        
        @java.lang.Override()
        @org.jetbrains.annotations.NotNull()
        public kotlinx.coroutines.flow.Flow<java.util.List<virtus.synergy.repository.data.tables.JournalEntryTable>> getJournalListFlow() {
            return null;
        }
        
        @java.lang.Override()
        @org.jetbrains.annotations.Nullable()
        public java.lang.Object getLastJournalEntry(@org.jetbrains.annotations.NotNull()
        kotlin.coroutines.Continuation<? super virtus.synergy.repository.data.tables.JournalEntryTable> $completion) {
            return null;
        }
        
        @java.lang.Override()
        @org.jetbrains.annotations.Nullable()
        public java.lang.Object getJournalBy(@org.jetbrains.annotations.NotNull()
        java.lang.String journalId, @org.jetbrains.annotations.NotNull()
        kotlin.coroutines.Continuation<? super virtus.synergy.repository.data.tables.JournalEntryTable> $completion) {
            return null;
        }
        
        @java.lang.Override()
        @org.jetbrains.annotations.Nullable()
        public java.lang.Object deleteEmotion(@org.jetbrains.annotations.NotNull()
        virtus.synergy.repository.data.tables.JournalEntryTable journalEntryTable, @org.jetbrains.annotations.NotNull()
        kotlin.coroutines.Continuation<? super kotlin.Unit> $completion) {
            return null;
        }
        
        @java.lang.Override()
        @org.jetbrains.annotations.Nullable()
        public java.lang.Object updateEmotion(@org.jetbrains.annotations.NotNull()
        virtus.synergy.repository.data.tables.JournalEntryTable journalEntryTable, @org.jetbrains.annotations.NotNull()
        kotlin.coroutines.Continuation<? super kotlin.Unit> $completion) {
            return null;
        }
    }
}