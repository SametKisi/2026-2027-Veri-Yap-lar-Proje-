Git ve GitHub Farkı  Git, bilgisayarınızda çalışan ve kaynak koddaki değişiklikleri yerel olarak sürümleyen dağıtık bir sürüm kontrol sistemidir. GitHub ise Git ile yönetilen depoları bulutta barındıran, ekip çalışmasını dallar (branch), Pull Request'ler ve kod incelemeleri üzerinden kolaylaştıran web tabanlı bir platformdur. Özetle Git değişiklik geçmişini ve dallanmayı kontrol ederken, GitHub bu çalışmayı ekip üyeleriyle paylaşmayı ve birleştirmeyi sağlar. 
1. Temel Kavramlar 
● Repository (Depo): Projenin dosyalarını ve tüm sürüm geçmişini tutan çalışma alanıdır.
 ● Working Directory, Staging Area ve Commit: Değişiklikler önce çalışma alanında yapılır, git add ile sıraya alınır (stage edilir) ve git commit ile geçmişe kalıcı bir kayıt olarak işlenir.
  ● Branch (Dal): Ana kodu etkilemeden yeni bir özellik veya düzeltme geliştirmek için açılan bağımsız çalışma hattıdır (yagmur-stack gibi). 
  ● Remote (origin) ve Pull Request (PR): Uzak sunucudaki depo genellikle origin olarak adlandırılır; bir daldaki değişikliklerin ana dala birleştirilmesi için Pull Request açılır. 
  2. Günlük Akış ve Temel Komutlar 
  ● git status: Değişen, takip edilmeyen veya commit'e hazır hale gelen dosyaları gösterir.
   ● git branch / git checkout -b <dal-adi>: Dalları listeler veya yeni bir dal oluşturup o dala geçer. 
   ● git add .: Değişiklikleri ve yeni dosyaları staging alanına ekler. 
   ● git commit -m "mesaj": Hazırlanan değişiklikleri açıklayıcı bir mesajla yerel depoya kaydeder.
    ● git pull origin <dal-adi>: Uzak depodaki güncel değişiklikleri çekip yerel dal ile birleştirir. 
    ● git push origin <dal-adi>: Yerel daldaki commit'leri GitHub'daki uzak depoya gönderir.
     ● git log --oneline: Commit geçmişini kısa satırlar halinde listeler. 
     3. Ekip Çalışmasında Dikkat Edilecekler
      ● Yeni modüller ve geliştirmeler ana dal yerine ayrı bir özellik dalında yapılmalıdır.
       ● Commit mesajları yapılan işi net ve anlaşılır biçimde özetlemelidir.
        ● Push ve birleştirme öncesi git status ve git pull ile güncel durumu kontrol etmek çakışma (merge conflict) riskini azaltır. 


        1. yagmur.stack ÖZET  Islem ve IslemYigini sınıflarıyla yapılan işlemleri yığın mantığında kaydetme ve geri alma altyapısını oluşturdum; OtelSistemi içine geri alma akışını entegre ederek DosyaYoneticisi üzerinden değişikliklerin oteller.txt dosyasına yansımasını sağladım. Ardından JavaFX tabanlı GeriAlEkrani arayüzünü geliştirip, VS Code üzerinde JavaFX SDK ve .vscode/launch.json (--module-path, --add-modules) ayarlarını yapılandırarak uygulamayı çalıştırılabilir hale getirdim.
         2. BU HAFTA NE YAPTIM Bu hafta geliştirme, test, sürüm kontrolü ve dokümantasyon adımlarını tamamladım: ● GeriAlEkrani penceresini çalıştırıp başlangıçta pasif olan Geri Al butonunun işlem eklendikçe aktifleştiğini ve geri alma yapıldığında oteller.txt dosyasının güncel duruma göre güncellendiğini doğruladım. ● Çalışmalarımı yagmur-stack dalında git add ., git commit ve git push origin yagmur-stack adımlarıyla uzak depoya gönderdim. ● GitHub Desktop ve tarayıcı üzerinden yagmur-stack dalından main dalına #11 numaralı Pull Request'i açtım ve ekip incelemesi/birleştirme aşamasına hazır hale getirdim. ● Git ile GitHub farkına dair notları ve yığın yapısına ilişkin teknik özeti hazırladım. 
         3. Neden Yığın (Stack) Kullanıldı? Geri alma (Undo) işlemlerinin temel kuralı LIFO (Last-In, First-Out — Son Giren İlk Çıkar) mantığıdır. Kullanıcı sisteme yeni bir otel eklediğinde veya bir oteli sildiğinde, geri al butonuna bastığında ilk olarak en son yapılan işlemin tersi uygulanmalıdır. Yığın veri yapısı, son işlemi doğrudan üstte (top) tuttuğu için geri alma sırasını karışıklığa yer bırakmadan, doğal ve tutarlı bir şekilde yönetir. 
         4. Projede Nerede Kullanılıyor? ● IslemYigini: Gerçekleşen işlemleri Islem nesnesi olarak yığına ekler (push) ve son işlemi yığından çıkarır (pop). ● OtelSistemi: Geri alma sırasında yığından çıkan işlemin türüne göre (OTEL_EKLE ise silme, OTEL_SIL ise yeniden ekleme) ters işlemi çalıştırır ve DosyaYoneticisi ile güncel kayıtları dosyaya yazar. ● GeriAlEkrani: Yığının boş olup olmamasına göre Geri Al butonunun aktif/pasif durumunu (setDisable) ve son işlem bilgisini ekranda günceller. 
         5. Zaman ve Alan Karmaşıklığı ● Zaman Karmaşıklığı: ○ Yığına ekleme (push), üstten çıkarma (pop) ve boş/tepe kontrolü (isEmpty / peek) işlemleri doğrudan uçtan yapıldığı için  𝑂(1) zaman alır. ○ Geri alma sırasında yığın üzerindeki işlem  𝑂(1) iken, DosyaYoneticisi 𝑂(𝑛) aracılığıyla değişikliğin oteller.txt dosyasına yazılması kayıt sayısına bağlı olarak  maliyet oluşturur. ● Alan Karmaşıklığı: 𝑛 ○ Yığında saklanan  adet işlem kaydı için ek bellek kullanımı 𝑂(𝑛) 'dir. 