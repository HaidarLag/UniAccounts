<div dir="rtl" align="right">

# شرح أنماط التصميم (Design Patterns) في مشروع UniAccounts

> الشرح هنا للأنماط السبعة الجديدة: **State، Observer، Strategy، Composite، Adapter، Decorator، Facade**.
> أما الأنماط القديمة (Builder، Prototype، Singleton) فلا نشرحها هنا.

---

## 1) نمط State (الحالة)

**الفكرة:** سلوك الكائن يتغير حسب **حالته الحالية**، وبدل كتابة `if/else` أو `switch` طويل على اسم الحالة، نجعل كل حالة **كلاساً مستقلاً** يعرف ما يُسمح به وما لا يُسمح.

**المشكلة التي يحلّها:** حساب الطالب له دورة حياة: جديد، نشط، موقوف، متخرّج. لا يجوز مثلاً أن يتخرج طالب موقوف، ولا أن يُفعَّل طالب متخرج. بدون النمط سنكتب شروطاً متشابكة في كل دالة.

**الأدوار في المشروع:**

| الدور | الكلاس | ملاحظة |
|---|---|---|
| Context (السياق) | `AccountLifecycle` | يحتفظ بالحالة الحالية ويمرّر لها كل طلب |
| State (الواجهة) | `AccountState` | `activate` و`suspend` و`graduate` و`canEnroll` |
| Base State | `BaseAccountState` | كل انتقال ممنوع افتراضياً ويرمي `IllegalStateException` |
| Concrete States | `PendingState` و`ActiveState` و`SuspendedState` و`GraduatedState` | كل واحدة تسمح بانتقالاتها فقط |

**مخطط الانتقالات:**

```
PENDING --activate--> ACTIVE --suspend--> SUSPENDED
                         |  <--activate--     
                         +--graduate--> GRADUATED (حالة نهائية)
```

**الكود المختصر:**

```java
// ActiveState: يسمح بالإيقاف والتخرج فقط
public void suspend(AccountLifecycle account) {
    account.changeState(new SuspendedState());
}

// AccountLifecycle: السياق يفوّض ولا يقرر
public void suspend() { state.suspend(this); }
```

**الناتج الفعلي:**

```
Error: Cannot graduate an account in state SUSPENDED
Error: Cannot activate an account in state GRADUATED
```

**لماذا الحالة داخل `AccountLifecycle` وليس في `StudentAccount`؟** لأن `StudentAccount` غير قابل للتعديل (Immutable) بسبب الـ Builder، فجعلنا الحالة المتغيرة في كائن مستقل.

**الفائدة:** إضافة حالة جديدة (مثلاً "مؤجَّل") = كلاس جديد فقط. **العيب:** عدد الكلاسات يزيد.

---

## 2) نمط Observer (المراقِب)

**الفكرة:** كائن واحد (**Subject**) يحتفظ بقائمة مراقبين (**Observers**)، وعندما يحدث شيء يخبرهم جميعاً تلقائياً، دون أن يعرف شيئاً عن تفاصيلهم. العلاقة "واحد إلى كثير" بتبعية ضعيفة (Loose Coupling).

**المشكلة التي يحلّها:** عند إضافة طالب أو تغيير حالته نريد: تسجيل في سجل التدقيق، وإرسال بريد، وربما أشياء أخرى لاحقاً. لو كتبنا كل ذلك داخل `StudentRepository` لأصبح مرتبطاً بكل شيء، وكل إضافة تعني تعديله.

**الأدوار في المشروع:**

| الدور | الكلاس | ملاحظة |
|---|---|---|
| Subject | `EventPublisher` | `attach` و`detach` و`publish` |
| Observer (الواجهة) | `AccountObserver` | دالة واحدة `update(AccountEvent)` |
| Event | `AccountEvent` | نوع الحدث (`ADDED` أو `STATE_CHANGED`) والحساب والرسالة |
| Concrete Observers | `AuditObserver` و`EmailNotificationObserver` | الأول يسجل في `AuditLogger`، والثاني يطبع بريداً (محاكاة) |

**الكود المختصر:**

```java
// EventPublisher
public void publish(AccountEvent event) {
    for (AccountObserver observer : observers) {
        observer.update(event);   // كل مراقب يتصرف على طريقته
    }
}
```

**ربطه بالمشروع:** `StudentRepository` و`AccountLifecycle` يستعملان نفس الـ `EventPublisher`. المستودع يضيف `AuditObserver` تلقائياً، والـ Facade يضيف `EmailNotificationObserver`.

**إضافة مراقب جديد دون تعديل أي كلاس موجود:**

```java
AccountObserver console = event ->
    System.out.println("[CUSTOM OBSERVER] " + event.getMessage());
repository.events().attach(console);
// ... وعند عدم الحاجة:
repository.events().detach(console);
```

**الناتج الفعلي:**

```
[AUDIT] Student 2026011: PENDING -> ACTIVE
[EMAIL] To: yacine@univ.dz | Student 2026011: PENDING -> ACTIVE
[CUSTOM OBSERVER] STATE_CHANGED -> Student 2026011: PENDING -> ACTIVE
```

بعد `detach` لا يظهر سطر `CUSTOM OBSERVER` في الحدث التالي.

**الفائدة:** المصدر لا يعرف من يستمع إليه. **تنبيه:** ترتيب إشعار المراقبين ليس مضموناً أن يهمّ، فلا تبنِ منطقاً يعتمد على ترتيبهم.

---

## 3) نمط Strategy (الاستراتيجية)

**الفكرة:** نعرّف **عائلة خوارزميات** تحت واجهة واحدة، ونضع كل خوارزمية في كلاس، ثم نجعل الكلاس المستعمل (**Context**) يستعمل أي واحدة منها ويمكن **تبديلها أثناء التشغيل**.

**المشكلة التي يحلّها:** طرق حساب الرسوم مختلفة: رسوم قياسية، طالب بمنحة لا يدفع، أو دفع حسب عدد المواد فقط. بدون النمط نكتب `if (scholarship) ... else if ...` داخل دالة واحدة تكبر مع كل حالة جديدة.

**الأدوار في المشروع:**

| الدور | الكلاس | ملاحظة |
|---|---|---|
| Strategy (الواجهة) | `FeeStrategy` | `calculate(StudentAccount)` و`describe()` |
| Concrete Strategies | `StandardFeeStrategy` | رسم حسب المستوى + 1500 لكل مادة |
| | `ScholarshipFeeStrategy` | صفر دائماً |
| | `PerCourseFeeStrategy` | سعر ثابت × عدد المواد |
| Context | `FeeCalculator` | يحتفظ بالاستراتيجية ويوفر `setStrategy` |

**الاستعمال والناتج الفعلي** (للطالب ALI: مستوى M2 ومادتان):

```java
FeeCalculator calculator = new FeeCalculator(new StandardFeeStrategy());
calculator.calculate(student3);                       // 33000.0

calculator.setStrategy(new ScholarshipFeeStrategy());
calculator.calculate(student3);                       // 0.0

calculator.setStrategy(new PerCourseFeeStrategy(3000));
calculator.calculate(student3);                       // 6000.0
```

الحساب الأول: 30000 (رسم M2) + 2×1500 = 33000.

**الفرق عن State:** الشكل متشابه (كائن يفوّض لكائن آخر)، لكن في **State** تنتقل الحالات بنفسها حسب الأحداث، وفي **Strategy** المستعمل **يختار** الخوارزمية من الخارج، والاستراتيجيات لا تعرف بعضها.

**الفائدة:** خوارزمية جديدة = كلاس جديد دون لمس الموجود (مبدأ Open/Closed).

---

## 4) نمط Composite (المركّب)

**الفكرة:** نتعامل مع **عنصر واحد** و**مجموعة عناصر** بنفس الطريقة، وبنفس الواجهة. المجموعة تحتوي عناصر أخرى (وقد تكون هي نفسها مجموعات)، فنحصل على بنية شجرية.

**المشكلة التي يحلّها:** الجامعة فيها كليات، والكلية فيها أقسام، والقسم فيه طلبة. نريد أن نسأل "كم طالب؟" و"كم المجموع من الرسوم؟" على أي مستوى، دون كتابة `if` و`instanceof` لمعرفة هل هذا طالب أم قسم.

**الأدوار في المشروع:**

| الدور | الكلاس | ملاحظة |
|---|---|---|
| Component (الواجهة المشتركة) | `UniversityUnit` | فيها `getStudentCount` و`getTotalFees` و`print` |
| Leaf (ورقة، بلا أبناء) | `StudentLeaf` | يلفّ `StudentAccount` واحد، عدده دائماً 1 |
| Composite (مركّب) | `UnitGroup` | يحتوي قائمة `UniversityUnit` ويمرّر العملية لكل ابن ثم يجمع النتائج |

**الكود المختصر:**

```java
// UnitGroup
public int getStudentCount() {
    int total = 0;
    for (UniversityUnit child : children) {
        total += child.getStudentCount();   // الابن قد يكون طالباً أو قسماً
    }
    return total;
}
```

**الاستعمال:**

```java
UnitGroup university = new UnitGroup("University")
    .add(new UnitGroup("Faculty of Sciences")
        .add(computerScience)
        .add(networks));
university.getStudentCount();   // 5
```

**الناتج الفعلي:**

```
+ University (5 students)
    + Faculty of Sciences (5 students)
        + Computer Science Dept (3 students)
            - ISMAIL LABBI [2026001, L3]
```

**الفائدة:** إضافة مستوى جديد (مثلاً "فرع") لا يغيّر أي كود موجود. **العيب:** الواجهة العامة تصبح عامة جداً، فالورقة تتحمل دوال لا معنى لها عندها (هنا حلّينا ذلك بأن كل العمليات منطقية للطالب أيضاً).

---

## 5) نمط Adapter (المحوّل)

**الفكرة:** كلاس يحوّل واجهة نظام موجود (لا نستطيع تعديله) إلى الواجهة التي يتوقعها نظامنا، مثل محوّل الكهرباء بين نوعين من المقابس.

**المشكلة التي يحلّها:** مكتب التسجيل القديم (نظام خارجي) يقبل فقط أسطراً نصية بصيغة:
`ID;NAME;YEAR;EMAIL;Y|N` مع اسم بحروف كبيرة، والمستوى كرقم من 1 إلى 5. بينما نحن نعمل بكائنات `StudentAccount` ومستويات مثل `L3` و`M2`.

**الأدوار في المشروع:**

| الدور | الكلاس | ملاحظة |
|---|---|---|
| Target (ما نريد استعماله) | `RegistrarGateway` | دالة واحدة: `export(StudentAccount)` |
| Adaptee (النظام القديم) | `LegacyRegistrarSystem` | لا نعدّله، يستقبل `insertRecord(String)` فقط |
| Adapter (المحوّل) | `LegacyRegistrarAdapter` | يطبّق `RegistrarGateway` ويحتوي النظام القديم |

**الكود المختصر:**

```java
public void export(StudentAccount account) {
    int year = LEVELS.indexOf(account.getLevel()) + 1;   // L3 -> 3, M2 -> 5
    String line = String.join(";",
        account.getId(),
        account.getFullName().toUpperCase(),
        String.valueOf(year),
        account.getEmail().toLowerCase(),
        account.hasScholarship() ? "Y" : "N");
    legacy.insertRecord(line);
}
```

**الناتج الفعلي:** `2026003;ALI;5;ali@univ.dz;Y`

**الفائدة:** باقي النظام يتعامل مع `RegistrarGateway` فقط، وإذا استبدلنا النظام القديم بآخر نكتب Adapter جديداً ولا نلمس بقية الكود. **الفرق عن Facade:** الـ Adapter يغيّر **شكل** واجهة واحدة، أما الـ Facade فيبسّط **مجموعة** أنظمة.

---

## 6) نمط Decorator (المزخرِف)

**الفكرة:** نضيف سلوكاً جديداً لكائن **أثناء التشغيل** بلفّه داخل كائن آخر له نفس الواجهة، بدلاً من الوراثة التي تثبّت الإضافات وقت الكتابة.

**المشكلة التي يحلّها:** رسوم الطالب قد تحتاج: رسم تسجيل، خصم، غرامة تأخير، وأي تركيبة منها. بالوراثة سنحتاج كلاساً لكل تركيبة (`StandardWithLate`، `StandardWithLateAndDiscount`...) وهذا ينفجر عددياً. بالـ Decorator نركّب ما نشاء.

**الأدوار في المشروع:**

| الدور | الكلاس |
|---|---|
| Component | `FeeStrategy` (الواجهة نفسها المستعملة في Strategy) |
| Concrete Component | `StandardFeeStrategy` أو `ScholarshipFeeStrategy` |
| Base Decorator | `FeeDecorator` (هو `FeeStrategy` ويحتوي `FeeStrategy`) |
| Concrete Decorators | `RegistrationFeeDecorator` و`DiscountDecorator` و`LateFeeDecorator` |

**الكود المختصر:**

```java
// LateFeeDecorator
public double calculate(StudentAccount account) {
    double amount = super.calculate(account);   // نحسب ما بداخلنا أولاً
    return amount + amount * percent / 100.0;   // ثم نضيف الغرامة
}
```

**الاستعمال (الترتيب مهم):**

```java
new LateFeeDecorator(
    new DiscountDecorator(
        new RegistrationFeeDecorator(new StandardFeeStrategy(), 2000),
        10),
    5);
```

**الحساب للطالبة SARA (مستوى L2 ومادتان، أي 20000 + 2×1500 = 23000):**

1. رسم التسجيل: 23000 + 2000 = 25000
2. خصم 10%: 25000 − 2500 = 22500
3. غرامة 5%: 22500 + 1125 = **23625** (وهو ما يطبعه البرنامج)

لو غيّرنا الترتيب (الغرامة قبل الخصم) قد تتغير النتيجة، لذلك ترتيب اللفّ جزء من المنطق.

**الفرق عن Strategy:** الـ Strategy **يستبدل** الخوارزمية كلها، والـ Decorator **يضيف** إلى نتيجة خوارزمية موجودة.

---

## 7) نمط Facade (الواجهة المبسّطة)

**الفكرة:** كلاس واحد يقدّم واجهة بسيطة فوق نظام معقّد مكوّن من عدة كلاسات، فيخفي التفاصيل عن من يستعمله.

**المشكلة التي يحلّها:** لتسجيل طالب وتفعيله وحساب رسومه وتصديره للنظام القديم، يحتاج المستعمل أن يعرف: `Builder` و`StudentRepository` و`AccountLifecycle` و`EventPublisher` و`FeeStrategy` والـ Decorators و`LegacyRegistrarAdapter`. هذا كثير ويسهل الخطأ فيه.

**في المشروع:** الكلاس `UniAccountsFacade` يخفي كل ذلك خلف دوال واضحة:

| الدالة | ما يخفيه خلفها |
|---|---|
| `register(...)` | Builder + Repository + إنشاء Lifecycle + إشعار الـ Observers |
| `activate / suspend / graduate` | نمط State |
| `calculateFee(id, paidLate)` | اختيار Strategy ثم تكديس Decorators |
| `exportAllToRegistrar()` | الـ Adapter والنظام القديم |
| `totalFees(unit)` | الـ Composite مع دالة الرسوم |

**الاستعمال:**

```java
UniAccountsFacade facade = new UniAccountsFacade();
facade.register("2026010", "SARA BENALI", "sara@univ.dz",
                "L2", "Computer Science", false, List.of("IHM", "GL"));
facade.activate("2026010");
facade.calculateFee("2026010", true);   // سطر واحد بدل عشرة
```

**الفائدة:** المستعمل (مثل واجهة رسومية مستقبلاً) يعتمد على كلاس واحد، ويمكننا تغيير الداخل بحرية. **تنبيه:** الـ Facade لا **يمنع** الوصول للأنظمة الداخلية، بل يوفّر طريقاً أسهل. وإن كبر كثيراً يتحول إلى "God Class"، فيجب أن يبقى مجرد منسّق يستدعي غيره دون منطق عمل خاص به.

---

## كيف تترابط الأنماط في المشروع

```
Facade ──> Builder + Singleton(Repository) ──publishes──> Observer (Audit, Email)
   │
   ├──> State (AccountLifecycle) ──publishes──> Observer
   ├──> Strategy (Standard / Scholarship / PerCourse) <── Decorator (Registration / Discount / Late)
   ├──> Adapter ──> نظام التسجيل القديم
   └──> Composite (University > Faculty > Department > Student) ──> يستدعي دالة الرسوم
```

</div>
