# DevTrack — Takım & Görev Takip Sistemi

Yazılım ekipleri için **rol tabanlı görev/hata takip** uygulaması. Görevler analiz → geliştirme → test
fazları arasında adım adım ilerler; her faz ilgili role atanır. Spring Boot tabanlı REST API +
tek sayfalık (SPA) yönetim arayüzü içerir.

> **Kısa özet:** JWT ile kimlik doğrulama, 7 farklı rol, faz-bazlı Kanban akışı, hata (bug) etiketi,
> dosya/ekran görüntüsü ekleme, proje bazlı olay günlüğü, "hangi gün ne yaptım" takvimi ve
> rol bazlı yetkilendirme (hem arayüzde hem sunucuda).

---

## İçindekiler
- [Özellikler](#özellikler)
- [Teknoloji Yığını](#teknoloji-yığını)
- [Roller ve Yetkiler](#roller-ve-yetkiler)
- [Görev İş Akışı (Faz Panosu)](#görev-i̇ş-akışı-faz-panosu)
- [Kurulum ve Çalıştırma](#kurulum-ve-çalıştırma)
- [Demo Hesaplar](#demo-hesaplar)
- [API Özeti](#api-özeti)
- [Proje Yapısı](#proje-yapısı)
- [Ortam Değişkenleri](#ortam-değişkenleri)
- [Güvenlik Notu](#güvenlik-notu)

---

## Özellikler

- **Kimlik doğrulama (JWT):** Kullanıcılar yalnızca giriş yapar; kendiliğinden kayıt (self-register) yoktur.
  Hesapları **Proje Yöneticisi (PM)** oluşturur ve rol atar.
- **Rol tabanlı yetkilendirme:** Hem arayüzde (yetkisiz butonlar hiç görünmez) hem de sunucuda
  (`@PreAuthorize`) çift katmanlı koruma.
- **Faz-bazlı görev akışı:** Görev soldan sağa ilerler (Analiz → Geliştirme → Test). Her aşamada
  görev, o aşamaya uygun role atanır.
- **Görev / Bug ayrımı:** Görevler `TASK` ya da `BUG` türünde olabilir; panoda sol üstte belirgin rozet.
- **Dosya ekleme + tür tespiti:** Göreve/yoruma dosya yüklenir; MIME türüne göre görsel/ekran görüntüsü
  otomatik algılanır ve işaretlenir.
- **Yorumlar & devir notları:** Görev ilerletilirken "ne yapıldı / sıradakine ne lazım" notu bırakılabilir.
- **Proje olay günlüğü:** "X projesinde sırasıyla neler olmuş?" — görev açma, faz geçişi, atama,
  yorum ve dosya olayları zaman sırasına göre listelenir.
- **Takvim:** "X. günde ne yaptım?" — kullanıcının günlük aktiviteleri.
- **Çalışma kaydı raporu:** Proje/rol/tarih kriterleriyle filtrelenebilir worklog raporu.
- **Dinamik filtreleme + sayfalama:** Görevler tür, bölüm, öncelik, etiket, atanan ve tarihe göre süzülür.

---

## Teknoloji Yığını

| Katman | Teknoloji |
|--------|-----------|
| Dil / Runtime | Java 17 |
| Çatı (framework) | Spring Boot 4.1 (Web MVC, Data JPA, Security, Validation) |
| Kimlik doğrulama | JWT (jjwt 0.12), BCrypt parola hash'leme |
| Veritabanı | PostgreSQL (JPA/Hibernate) |
| API dokümanı | springdoc-openapi (Swagger UI) |
| Arayüz | Statik tek sayfa (HTML/CSS/JS) — harici çatı yok |
| Derleme | Maven (mvnw wrapper) |

---

## Roller ve Yetkiler

| Rol | Ne yapabilir? |
|-----|----------------|
| `PROJECT_MANAGER` | Kullanıcı oluştur/düzenle/sil, rol atama, proje oluştur/düzenle/sil, projeye kişi ekleme. Tüm raporları görür. |
| `ANALYST` | Görev/bug **oluşturma** ve **silme**; analiz aşamalarını yürütme. |
| `BACKEND_DEVELOPER` `FRONTEND_DEVELOPER` `DEVOPS_DEVELOPER` `DATA_DEVELOPER` | Geliştirme aşamalarındaki görevleri üstlenir (herhangi bir geliştirici alabilir). |
| `TESTER` | Test aşamalarındaki görevleri üstlenir. |

- **Görev panosu ortaktır:** Herkes tüm akışı (tüm aşamaları) görür; isterse kullanıcıya göre filtreler.
- **Kişisel raporlar/takvim** kişiye özeldir; PM tüm kullanıcıları görebilir.
- **Kullanıcılar sekmesi** yalnızca `ANALYST` ve `PROJECT_MANAGER`'a görünür.

---

## Görev İş Akışı (Faz Panosu)

Görev bir sonraki aşamaya "İlerlet" ile taşınır ve o aşamaya uygun role atanır:

```
PHASE
  └─▶ ANALYSIS_BACKLOG ─▶ DOC_PREPARATION ─▶ DOC_REVISION ─▶ COMPLETED_ANALYSIS   (ANALYST)
        └─▶ DEVELOPMENT_BACKLOG ─▶ IN_DEVELOPMENT ─▶ DEVELOPMENT_COMPLETED         (herhangi bir GELİŞTİRİCİ)
              └─▶ TEST_BACKLOG ─▶ IN_TEST ─▶ TEST_COMPLETED                        (TESTER)
```

- **Analiz aşamaları →** `ANALYST`
- **Geliştirme aşamaları →** dört geliştirici rolünden herhangi biri (backend/frontend/devops/data)
- **Test aşamaları →** `TESTER`

Her faz geçişinde:
1. Görev, seçilen (ya da uygun roldeki otomatik) kişiye atanır.
2. O gün için bir **çalışma kaydı (worklog)** oluşturulur.
3. **Olay günlüğüne** kayıt düşülür.
4. İsteğe bağlı **devir notu** yorum olarak eklenir.

---

## Kurulum ve Çalıştırma

### Gereksinimler
- Java 17+
- Docker (PostgreSQL için) ya da yerel bir PostgreSQL kurulumu
- Maven gerekmez — `mvnw` wrapper yeterli

### 1) PostgreSQL'i başlat (Docker ile)
Uygulama varsayılan olarak `localhost:5433/devteam` veritabanına bağlanır:

```bash
docker run --name vbt-pg -e POSTGRES_USER=devteam -e POSTGRES_PASSWORD=devteam \
  -e POSTGRES_DB=devteam -p 5433:5432 -v vbt-pg-data:/var/lib/postgresql/data -d postgres
```

> Konteyner zaten oluşturulduysa: `docker start vbt-pg`

### 2) Uygulamayı çalıştır

```bash
# Windows
./mvnw.cmd spring-boot:run
# Linux/Mac
./mvnw spring-boot:run
```

Şema `spring.jpa.hibernate.ddl-auto=update` ile otomatik oluşturulur.

### 3) Eriş
- **Arayüz:** http://localhost:8080
- **Swagger (API dokümanı):** http://localhost:8080/swagger-ui/index.html
- **H2 Console (genel JDBC konsolu):** http://localhost:8080/h2-console

İlk açılışta veritabanında `pm@vbt.com` yoksa otomatik bir **Proje Yöneticisi** hesabı oluşturulur
(bkz. [Demo Hesaplar](#demo-hesaplar)). Giriş ekranındaki **"🔑 PM olarak panele gir"** butonuyla
tek tıkla bu hesaba girebilirsiniz.

---

## Demo Hesaplar

Tüm hesapların parolası: **`12345678`**

| Rol | E-posta |
|-----|---------|
| PROJECT_MANAGER | `pm@vbt.com` |
| ANALYST | `analist@vbt.com` |
| BACKEND_DEVELOPER | `backend@vbt.com` |
| FRONTEND_DEVELOPER | `frontend@vbt.com` |
| DEVOPS_DEVELOPER | `devops@vbt.com` |
| DATA_DEVELOPER | `data@vbt.com` |
| TESTER | `tester@vbt.com` |

> Not: Yalnızca `pm@vbt.com` otomatik seed edilir. Diğer roller için hesapları PM panelinden
> oluşturabilir ya da veritabanına elle ekleyebilirsiniz.

---

## API Özeti

Tüm uçlar (login hariç) `Authorization: Bearer <token>` başlığı ister.

| Alan | Uç | Yetki |
|------|----|-------|
| **Kimlik** | `POST /api/auth/login` | Herkese açık |
| **Kullanıcılar** | `GET /api/users`, `GET /api/users/{id}` | Giriş yapan |
| | `POST/PUT/DELETE /api/users/{id}` | `PROJECT_MANAGER` |
| **Projeler** | `GET /api/projects`, `GET /api/projects/{id}` | Giriş yapan |
| | `POST/PUT/DELETE /api/projects`, `POST /api/projects/{id}/members` | `PROJECT_MANAGER` |
| **Görevler** | `GET /api/tasks` (filtre + sayfalama), `GET /api/tasks/{id}` | Giriş yapan |
| | `POST /api/tasks` | `ANALYST` |
| | `POST /api/tasks/{id}/advance` (faz ilerlet) | Giriş yapan |
| | `DELETE /api/tasks/{id}` | `ANALYST` |
| **Yorumlar** | `GET/POST /api/comments`, `GET /api/comments/task/{taskId}` | Giriş yapan |
| **Ekler** | `POST /api/tasks/{taskId}/attachments` (multipart), `GET /api/attachments/{id}/download` | Giriş yapan |
| **Raporlar** | `GET /api/reports/worklogs`, `GET /api/reports/activity?projectId=`, `GET /api/reports/calendar` | Giriş yapan (kapsam role göre) |
| **Etiketler / Worklog** | `/api/tags`, `/api/worklogs` (CRUD) | Giriş yapan |

Görev filtreleri: `?type=BUG&section=BACKEND&status=IN_DEVELOPMENT&priority=HIGH&tag=...&assigneeId=...&startDate=...&endDate=...&page=0&size=20&sort=dueDate,asc`

---

## Proje Yapısı

```
src/main/java/com/teamtracker/vbt
├── config/          # OpenAPI ayarı, ilk PM'i oluşturan DataSeeder
├── controller/      # REST uçları (auth, user, project, task, comment, attachment, report, tag, worklog)
├── dto/
│   ├── request/     # İstek gövdeleri (validasyonlu)
│   └── response/    # Yanıt gövdeleri (entity'leri düzleştirir)
├── exception/       # Global hata yönetimi + özel istisnalar
├── mapper/          # Entity <-> DTO dönüşümleri
├── model/           # JPA entity'leri + enum'lar (Role, TaskStatus, TaskType, ...)
├── repository/      # Spring Data JPA repository'leri
├── security/        # JWT üretme/doğrulama, filtre, SecurityConfig, UserDetails
├── service/         # İş kuralları (görev akışı, yetki, dosya, olay günlüğü)
└── specification/   # Dinamik filtreleme (JPA Specification)

src/main/resources
├── application.properties   # DB, JWT, seed, dosya yükleme ayarları
└── static/index.html        # Tek sayfalık yönetim arayüzü (HTML/CSS/JS)
```

---

## Ortam Değişkenleri

Varsayılanlar `application.properties` içindedir; production'da ortam değişkeniyle ezin:

| Değişken | Varsayılan | Açıklama |
|----------|-----------|----------|
| `JWT_SECRET` | (yer tutucu) | JWT imza anahtarı — en az 32 karakter olmalı |
| `SEED_PM_EMAIL` | `pm@vbt.com` | İlk PM hesabının e-postası |
| `SEED_PM_PASSWORD` | `12345678` | İlk PM hesabının parolası |
| `UPLOAD_DIR` | `uploads` | Yüklenen dosyaların yazıldığı klasör |
| `spring.datasource.*` | `localhost:5433/devteam` | Veritabanı bağlantısı |

---

## Güvenlik Notu

> ⚠️ Bu depodaki `application.properties` **yerel geliştirme** varsayılanları içerir: örnek JWT secret,
> veritabanı parolası (`devteam`) ve seed PM parolası (`12345678`). Bunlar **yalnızca yerel çalışma
> içindir**. Gerçek bir ortama alırken JWT secret'ı, veritabanı kimlik bilgilerini ve seed parolasını
> mutlaka güçlü değerlerle (ortam değişkeniyle) değiştirin.

Parolalar veritabanında **BCrypt** ile hash'lenir; düz metin saklanmaz. Oturumlar durum tutmaz (stateless),
her istek JWT ile doğrulanır.
