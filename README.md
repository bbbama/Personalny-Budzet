# Dokumentacja projektu - Aplikacja Budzetowa

Aplikacja sluzy do monitorowania domowych finansow. Pozwala na zakladanie kont, dodawanie do nich wplywow oraz wydatkow, a takze sprawdzanie ogolnego podsumowania pieniedzy.

## Jak uruchomic projekt

### Baza danych
Do dzialania potrzebna jest baza danych PostgreSQL.
1. Nalezy stworzyc baze o nazwie: budget.
2. Parametry polaczenia znajduja sie w pliku application.properties.

### Backend (Serwer)
1. Otworz glowny folder projektu w terminalu.
2. Uruchom serwer komenda:
   ./mvnw spring-boot:run
3. Serwer bedzie dostepny pod adresem http://localhost:8080.

### Frontend (Interfejs)
1. Przejdz do folderu frontend:
   cd frontend
2. Zainstaluj biblioteki:
   npm install
3. Uruchom aplikacje:
   npm run dev
4. Otworz link wyswietlony w konsoli (zazwyczaj http://localhost:5173).

## Lista kontrolerow (API)

W aplikacji dzialaja trzy glowne kontrolery:

1. AccountController - Obsluguje konta:
   - Wyswietlanie wszystkich kont.
   - Wyswietlanie konkretnego konta po ID.
   - Dodawanie nowego konta.
   - Usuwanie konta (jesli nie ma przypisanych transakcji).

2. TransactionController - Obsluguje operacje finansowe:
   - Dodawanie nowej transakcji (wydatek lub przychod).
   - Usuwanie transakcji (co automatycznie aktualizuje stan konta).

3. SummaryController - Statystyki:
   - Wyswietla sume wszystkich przychodow, wydatkow oraz podzial wydatkow na kategorie.

## Struktura bazy danych

Baza sklada sie z dwoch glownych tabel:

1. Tabela accounts (Konta):
   - id: klucz glowny.
   - name: nazwa konta.
   - balance: aktualny stan konta.

2. Tabela transactions (Transakcje):
   - id: klucz glowny.
   - amount: kwota transakcji.
   - type: typ (INCOME lub EXPENSE).
   - category: kategoria (np. JEDZENIE, TRANSPORT, WYNAGRODZENIE).
   - comment: opcjonalny opis.
   - date: data wykonania.
   - account_id: powiazanie z konkretnym kontem z tabeli accounts.

## Dodatkowe informacje
Testy logiczne serwisu mozna uruchomic komenda: ./mvnw test
Dokumentacja techniczna endpointow jest pod adresem: http://localhost:8080/swagger-ui.html
