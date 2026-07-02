## Enterprise Database Architecture

### Version 1.0

---

# 1. DATABASE STRATEGY

NovaCare sử dụng:

<pre class="overflow-visible! px-0!" data-start="185" data-end="225"><div class="relative w-full mt-4 mb-1"><div class=""><div class="contents"><div class="relative"><div class="h-full min-h-0 min-w-0"><div class="h-full min-h-0 min-w-0"><div class="border border-token-border-light border-radius-3xl corner-superellipse/1.1 rounded-3xl"><div class="h-full w-full border-radius-3xl bg-token-bg-elevated-secondary corner-superellipse/1.1 overflow-clip rounded-3xl lxnfua_clipPathFallback"><div class="pointer-events-none absolute end-1.5 top-1 z-2 md:end-2 md:top-1"></div><div class="relative"><div class="pe-11 pt-3"><div class="relative z-0 flex max-w-full"><div id="code-block-viewer" dir="ltr" class="q9tKkq_viewer cm-editor z-10 light:cm-light dark:cm-light flex h-full w-full flex-col items-stretch ͼs ͼ16"><div class="cm-scroller"><pre class="cm-content q9tKkq_readonly m-0"><code><span>Database Per Service Pattern</span></code></pre></div></div></div></div></div></div></div></div></div><div class=""><div class=""></div></div></div></div></div></div></pre>

Mỗi Microservice sở hữu database riêng.

```Mermaid
graph TD

IDENTITY[his_identity_db]

PATIENT[his_patient_db]

APPOINTMENT[his_appointment_db]

EMR[his_emr_db]

PHARMACY[his_pharmacy_db]

BILLING[his_billing_db]

LAB[his_lab_db]

RIS[his_ris_db]

REPORT[his_report_db]

```


# 2. COMMON AUDIT COLUMNS

Tất cả bảng đều có:

| Column     | Type         |
| ---------- | ------------ |
| id         | BIGSERIAL    |
| created_at | TIMESTAMP    |
| updated_at | TIMESTAMP    |
| created_by | VARCHAR(100) |
| updated_by | VARCHAR(100) |
| version    | BIGINT       |

---

# 3. IDENTITY SERVICE DATABASE

Database:

<pre class="overflow-visible! px-0!" data-start="802" data-end="828"><div class="relative w-full mt-4 mb-1"><div class=""><div class="contents"><div class="border border-token-border-light border-radius-3xl corner-superellipse/1.1 rounded-3xl"><div class="relative h-full w-full border-radius-3xl bg-token-bg-elevated-secondary corner-superellipse/1.1 overflow-clip rounded-3xl lxnfua_clipPathFallback"><div class="pointer-events-none absolute inset-x-4 top-12 bottom-4"><div class="pointer-events-none sticky z-40 shrink-0 z-1!"><div class="sticky bg-token-border-light"></div></div></div><div class="relative"><div class="h-full min-h-0 min-w-0"><div class="h-full min-h-0 min-w-0"><div class=""><div class="relative"><div class=""><div class="relative z-0 flex max-w-full"><div id="code-block-viewer" dir="ltr" class="q9tKkq_viewer cm-editor z-10 light:cm-light dark:cm-light flex h-full w-full flex-col items-stretch ͼs ͼ16"><div class="cm-scroller"><pre class="cm-content q9tKkq_readonly m-0"><code><span>his_identity_db</span></code></pre></div></div></div></div></div></div></div></div><div class=""><div class=""></div></div></div></div></div></div></div></div></pre>

---

## user_accounts

<pre class="overflow-visible! px-0!" data-start="853" data-end="1225"><div class="relative w-full mt-4 mb-1"><div class=""><div class="contents"><div class="border border-token-border-light border-radius-3xl corner-superellipse/1.1 rounded-3xl"><div class="relative h-full w-full border-radius-3xl bg-token-bg-elevated-secondary corner-superellipse/1.1 overflow-clip rounded-3xl lxnfua_clipPathFallback"><div class="pointer-events-none absolute inset-x-4 top-12 bottom-4"><div class="pointer-events-none sticky z-40 shrink-0 z-1!"><div class="sticky bg-token-border-light"></div></div></div><div class="relative"><div class="h-full min-h-0 min-w-0"><div class="h-full min-h-0 min-w-0"><div class=""><div class="relative"><div class=""><div class="relative z-0 flex max-w-full"><div id="code-block-viewer" dir="ltr" class="q9tKkq_viewer cm-editor z-10 light:cm-light dark:cm-light flex h-full w-full flex-col items-stretch ͼs ͼ16"><div class="cm-scroller"><pre class="cm-content q9tKkq_readonly m-0"><code><span class="ͼv">CREATE</span><span></span><span class="ͼv">TABLE</span><span> user_accounts (</span><br/><span>    id BIGSERIAL </span><span class="ͼv">PRIMARY</span><span></span><span class="ͼv">KEY</span><span>,</span><br/><br/><span>    username </span><span class="ͼ11">VARCHAR</span><span>(</span><span class="ͼy">100</span><span>) </span><span class="ͼv">UNIQUE</span><span></span><span class="ͼv">NOT</span><span></span><span class="ͼy">NULL</span><span>,</span><br/><br/><span>    email </span><span class="ͼ11">VARCHAR</span><span>(</span><span class="ͼy">255</span><span>) </span><span class="ͼv">UNIQUE</span><span></span><span class="ͼv">NOT</span><span></span><span class="ͼy">NULL</span><span>,</span><br/><br/><span>    password_hash </span><span class="ͼ11">VARCHAR</span><span>(</span><span class="ͼy">255</span><span>) </span><span class="ͼv">NOT</span><span></span><span class="ͼy">NULL</span><span>,</span><br/><br/><span>    profile_id BIGINT,</span><br/><br/><span>    active </span><span class="ͼ11">BOOLEAN</span><span></span><span class="ͼv">DEFAULT</span><span></span><span class="ͼy">TRUE</span><span>,</span><br/><br/><span>    locked </span><span class="ͼ11">BOOLEAN</span><span></span><span class="ͼv">DEFAULT</span><span></span><span class="ͼy">FALSE</span><span>,</span><br/><br/><span>    last_login </span><span class="ͼ11">TIMESTAMP</span><span>,</span><br/><br/><span>    created_at </span><span class="ͼ11">TIMESTAMP</span><span>,</span><br/><br/><span>    updated_at </span><span class="ͼ11">TIMESTAMP</span><br/><span>);</span></code></pre></div></div></div></div></div></div></div></div><div class=""><div class=""></div></div></div></div></div></div></div></div></pre>

---

## roles

<pre class="overflow-visible! px-0!" data-start="1242" data-end="1383"><div class="relative w-full mt-4 mb-1"><div class=""><div class="contents"><div class="border border-token-border-light border-radius-3xl corner-superellipse/1.1 rounded-3xl"><div class="relative h-full w-full border-radius-3xl bg-token-bg-elevated-secondary corner-superellipse/1.1 overflow-clip rounded-3xl lxnfua_clipPathFallback"><div class="pointer-events-none absolute inset-x-4 top-12 bottom-4"><div class="pointer-events-none sticky z-40 shrink-0 z-1!"><div class="sticky bg-token-border-light"></div></div></div><div class="relative"><div class="h-full min-h-0 min-w-0"><div class="h-full min-h-0 min-w-0"><div class=""><div class="relative"><div class=""><div class="relative z-0 flex max-w-full"><div id="code-block-viewer" dir="ltr" class="q9tKkq_viewer cm-editor z-10 light:cm-light dark:cm-light flex h-full w-full flex-col items-stretch ͼs ͼ16"><div class="cm-scroller"><pre class="cm-content q9tKkq_readonly m-0"><code><span class="ͼv">CREATE</span><span></span><span class="ͼv">TABLE</span><span> roles (</span><br/><br/><span>    id BIGSERIAL </span><span class="ͼv">PRIMARY</span><span></span><span class="ͼv">KEY</span><span>,</span><br/><br/><span>    code </span><span class="ͼ11">VARCHAR</span><span>(</span><span class="ͼy">50</span><span>) </span><span class="ͼv">UNIQUE</span><span>,</span><br/><br/><span>    name </span><span class="ͼ11">VARCHAR</span><span>(</span><span class="ͼy">100</span><span>),</span><br/><br/><span>    description TEXT</span><br/><span>);</span></code></pre></div></div></div></div></div></div></div></div><div class=""><div class=""></div></div></div></div></div></div></div></div></pre>

Ví dụ:

<pre class="overflow-visible! px-0!" data-start="1393" data-end="1466"><div class="relative w-full mt-4 mb-1"><div class=""><div class="contents"><div class="relative"><div class="h-full min-h-0 min-w-0"><div class="h-full min-h-0 min-w-0"><div class="border border-token-border-light border-radius-3xl corner-superellipse/1.1 rounded-3xl"><div class="h-full w-full border-radius-3xl bg-token-bg-elevated-secondary corner-superellipse/1.1 overflow-clip rounded-3xl lxnfua_clipPathFallback"><div class="pointer-events-none absolute end-1.5 top-1 z-2 md:end-2 md:top-1"></div><div class="relative"><div class="pe-11 pt-3"><div class="relative z-0 flex max-w-full"><div id="code-block-viewer" dir="ltr" class="q9tKkq_viewer cm-editor z-10 light:cm-light dark:cm-light flex h-full w-full flex-col items-stretch ͼs ͼ16"><div class="cm-scroller"><pre class="cm-content q9tKkq_readonly m-0"><code><span>ADMIN</span><br/><span>DOCTOR</span><br/><span>NURSE</span><br/><span>PATIENT</span><br/><span>PHARMACIST</span><br/><span>ACCOUNTANT</span><br/><span>RECEPTIONIST</span></code></pre></div></div></div></div></div></div></div></div></div><div class=""><div class=""></div></div></div></div></div></div></pre>

---

## permissions

<pre class="overflow-visible! px-0!" data-start="1489" data-end="1634"><div class="relative w-full mt-4 mb-1"><div class=""><div class="contents"><div class="border border-token-border-light border-radius-3xl corner-superellipse/1.1 rounded-3xl"><div class="relative h-full w-full border-radius-3xl bg-token-bg-elevated-secondary corner-superellipse/1.1 overflow-clip rounded-3xl lxnfua_clipPathFallback"><div class="pointer-events-none absolute inset-x-4 top-12 bottom-4"><div class="pointer-events-none sticky z-40 shrink-0 z-1!"><div class="sticky bg-token-border-light"></div></div></div><div class="relative"><div class="h-full min-h-0 min-w-0"><div class="h-full min-h-0 min-w-0"><div class=""><div class="relative"><div class=""><div class="relative z-0 flex max-w-full"><div id="code-block-viewer" dir="ltr" class="q9tKkq_viewer cm-editor z-10 light:cm-light dark:cm-light flex h-full w-full flex-col items-stretch ͼs ͼ16"><div class="cm-scroller"><pre class="cm-content q9tKkq_readonly m-0"><code><span class="ͼv">CREATE</span><span></span><span class="ͼv">TABLE</span><span> permissions (</span><br/><br/><span>    id BIGSERIAL </span><span class="ͼv">PRIMARY</span><span></span><span class="ͼv">KEY</span><span>,</span><br/><br/><span>    code </span><span class="ͼ11">VARCHAR</span><span>(</span><span class="ͼy">100</span><span>),</span><br/><br/><span></span><span class="ͼv">module</span><span></span><span class="ͼ11">VARCHAR</span><span>(</span><span class="ͼy">100</span><span>),</span><br/><br/><span></span><span class="ͼv">action</span><span></span><span class="ͼ11">VARCHAR</span><span>(</span><span class="ͼy">50</span><span>)</span><br/><span>);</span></code></pre></div></div></div></div></div></div></div></div><div class=""><div class=""></div></div></div></div></div></div></div></div></pre>

---

## user_roles

<pre class="overflow-visible! px-0!" data-start="1656" data-end="1772"><div class="relative w-full mt-4 mb-1"><div class=""><div class="contents"><div class="border border-token-border-light border-radius-3xl corner-superellipse/1.1 rounded-3xl"><div class="relative h-full w-full border-radius-3xl bg-token-bg-elevated-secondary corner-superellipse/1.1 overflow-clip rounded-3xl lxnfua_clipPathFallback"><div class="pointer-events-none absolute inset-x-4 top-12 bottom-4"><div class="pointer-events-none sticky z-40 shrink-0 z-1!"><div class="sticky bg-token-border-light"></div></div></div><div class="relative"><div class="h-full min-h-0 min-w-0"><div class="h-full min-h-0 min-w-0"><div class=""><div class="relative"><div class=""><div class="relative z-0 flex max-w-full"><div id="code-block-viewer" dir="ltr" class="q9tKkq_viewer cm-editor z-10 light:cm-light dark:cm-light flex h-full w-full flex-col items-stretch ͼs ͼ16"><div class="cm-scroller"><pre class="cm-content q9tKkq_readonly m-0"><code><span class="ͼv">CREATE</span><span></span><span class="ͼv">TABLE</span><span> user_roles (</span><br/><br/><span>    user_id BIGINT,</span><br/><br/><span>    role_id BIGINT,</span><br/><br/><span></span><span class="ͼv">PRIMARY</span><span></span><span class="ͼv">KEY</span><span>(user_id, role_id)</span><br/><span>);</span></code></pre></div></div></div></div></div></div></div></div><div class=""><div class=""></div></div></div></div></div></div></div></div></pre>

---

## staff_profiles

<pre class="overflow-visible! px-0!" data-start="1798" data-end="2222"><div class="relative w-full mt-4 mb-1"><div class=""><div class="contents"><div class="border border-token-border-light border-radius-3xl corner-superellipse/1.1 rounded-3xl"><div class="relative h-full w-full border-radius-3xl bg-token-bg-elevated-secondary corner-superellipse/1.1 overflow-clip rounded-3xl lxnfua_clipPathFallback"><div class="pointer-events-none absolute inset-x-4 top-12 bottom-4"><div class="pointer-events-none sticky z-40 shrink-0 z-1!"><div class="sticky bg-token-border-light"></div></div></div><div class="relative"><div class="h-full min-h-0 min-w-0"><div class="h-full min-h-0 min-w-0"><div class=""><div class="relative"><div class=""><div class="relative z-0 flex max-w-full"><div id="code-block-viewer" dir="ltr" class="q9tKkq_viewer cm-editor z-10 light:cm-light dark:cm-light flex h-full w-full flex-col items-stretch ͼs ͼ16"><div class="cm-scroller"><pre class="cm-content q9tKkq_readonly m-0"><code><span class="ͼv">CREATE</span><span></span><span class="ͼv">TABLE</span><span> staff_profiles (</span><br/><br/><span>    id BIGSERIAL </span><span class="ͼv">PRIMARY</span><span></span><span class="ͼv">KEY</span><span>,</span><br/><br/><span>    employee_code </span><span class="ͼ11">VARCHAR</span><span>(</span><span class="ͼy">50</span><span>) </span><span class="ͼv">UNIQUE</span><span>,</span><br/><br/><span>    full_name </span><span class="ͼ11">VARCHAR</span><span>(</span><span class="ͼy">255</span><span>),</span><br/><br/><span>    practitioner_license </span><span class="ͼ11">VARCHAR</span><span>(</span><span class="ͼy">100</span><span>),</span><br/><br/><span>    department_id BIGINT,</span><br/><br/><span>    room_id BIGINT,</span><br/><br/><span>    phone </span><span class="ͼ11">VARCHAR</span><span>(</span><span class="ͼy">20</span><span>),</span><br/><br/><span>    email </span><span class="ͼ11">VARCHAR</span><span>(</span><span class="ͼy">255</span><span>),</span><br/><br/><span>    gender </span><span class="ͼ11">VARCHAR</span><span>(</span><span class="ͼy">20</span><span>),</span><br/><br/><span>    date_of_birth </span><span class="ͼ11">DATE</span><span>,</span><br/><br/><span>    hire_date </span><span class="ͼ11">DATE</span><span>,</span><br/><br/><span>    active </span><span class="ͼ11">BOOLEAN</span><span>,</span><br/><br/><span>    created_at </span><span class="ͼ11">TIMESTAMP</span><span>,</span><br/><br/><span>    updated_at </span><span class="ͼ11">TIMESTAMP</span><br/><span>);</span></code></pre></div></div></div></div></div></div></div></div><div class=""><div class=""></div></div></div></div></div></div></div></div></pre>

---

# 4. MASTER DATA DATABASE

Database:

<pre class="overflow-visible! px-0!" data-start="2267" data-end="2291"><div class="relative w-full mt-4 mb-1"><div class=""><div class="contents"><div class="border border-token-border-light border-radius-3xl corner-superellipse/1.1 rounded-3xl"><div class="relative h-full w-full border-radius-3xl bg-token-bg-elevated-secondary corner-superellipse/1.1 overflow-clip rounded-3xl lxnfua_clipPathFallback"><div class="pointer-events-none absolute inset-x-4 top-12 bottom-4"><div class="pointer-events-none sticky z-40 shrink-0 z-1!"><div class="sticky bg-token-border-light"></div></div></div><div class="relative"><div class="h-full min-h-0 min-w-0"><div class="h-full min-h-0 min-w-0"><div class=""><div class="relative"><div class=""><div class="relative z-0 flex max-w-full"><div id="code-block-viewer" dir="ltr" class="q9tKkq_viewer cm-editor z-10 light:cm-light dark:cm-light flex h-full w-full flex-col items-stretch ͼs ͼ16"><div class="cm-scroller"><pre class="cm-content q9tKkq_readonly m-0"><code><span>his_master_db</span></code></pre></div></div></div></div></div></div></div></div><div class=""><div class=""></div></div></div></div></div></div></div></div></pre>

---

## departments

<pre class="overflow-visible! px-0!" data-start="2314" data-end="2482"><div class="relative w-full mt-4 mb-1"><div class=""><div class="contents"><div class="border border-token-border-light border-radius-3xl corner-superellipse/1.1 rounded-3xl"><div class="relative h-full w-full border-radius-3xl bg-token-bg-elevated-secondary corner-superellipse/1.1 overflow-clip rounded-3xl lxnfua_clipPathFallback"><div class="pointer-events-none absolute inset-x-4 top-12 bottom-4"><div class="pointer-events-none sticky z-40 shrink-0 z-1!"><div class="sticky bg-token-border-light"></div></div></div><div class="relative"><div class="h-full min-h-0 min-w-0"><div class="h-full min-h-0 min-w-0"><div class=""><div class="relative"><div class=""><div class="relative z-0 flex max-w-full"><div id="code-block-viewer" dir="ltr" class="q9tKkq_viewer cm-editor z-10 light:cm-light dark:cm-light flex h-full w-full flex-col items-stretch ͼs ͼ16"><div class="cm-scroller"><pre class="cm-content q9tKkq_readonly m-0"><code><span class="ͼv">CREATE</span><span></span><span class="ͼv">TABLE</span><span> departments (</span><br/><br/><span>    id BIGSERIAL </span><span class="ͼv">PRIMARY</span><span></span><span class="ͼv">KEY</span><span>,</span><br/><br/><span>    code </span><span class="ͼ11">VARCHAR</span><span>(</span><span class="ͼy">50</span><span>) </span><span class="ͼv">UNIQUE</span><span>,</span><br/><br/><span>    name </span><span class="ͼ11">VARCHAR</span><span>(</span><span class="ͼy">255</span><span>),</span><br/><br/><span>    description TEXT,</span><br/><br/><span>    active </span><span class="ͼ11">BOOLEAN</span><br/><span>);</span></code></pre></div></div></div></div></div></div></div></div><div class=""><div class=""></div></div></div></div></div></div></div></div></pre>

---

## rooms

<pre class="overflow-visible! px-0!" data-start="2499" data-end="2692"><div class="relative w-full mt-4 mb-1"><div class=""><div class="contents"><div class="border border-token-border-light border-radius-3xl corner-superellipse/1.1 rounded-3xl"><div class="relative h-full w-full border-radius-3xl bg-token-bg-elevated-secondary corner-superellipse/1.1 overflow-clip rounded-3xl lxnfua_clipPathFallback"><div class="pointer-events-none absolute inset-x-4 top-12 bottom-4"><div class="pointer-events-none sticky z-40 shrink-0 z-1!"><div class="sticky bg-token-border-light"></div></div></div><div class="relative"><div class="h-full min-h-0 min-w-0"><div class="h-full min-h-0 min-w-0"><div class=""><div class="relative"><div class=""><div class="relative z-0 flex max-w-full"><div id="code-block-viewer" dir="ltr" class="q9tKkq_viewer cm-editor z-10 light:cm-light dark:cm-light flex h-full w-full flex-col items-stretch ͼs ͼ16"><div class="cm-scroller"><pre class="cm-content q9tKkq_readonly m-0"><code><span class="ͼv">CREATE</span><span></span><span class="ͼv">TABLE</span><span> rooms (</span><br/><br/><span>    id BIGSERIAL </span><span class="ͼv">PRIMARY</span><span></span><span class="ͼv">KEY</span><span>,</span><br/><br/><span>    room_code </span><span class="ͼ11">VARCHAR</span><span>(</span><span class="ͼy">50</span><span>),</span><br/><br/><span>    room_name </span><span class="ͼ11">VARCHAR</span><span>(</span><span class="ͼy">255</span><span>),</span><br/><br/><span>    department_id BIGINT,</span><br/><br/><span>    floor </span><span class="ͼ11">VARCHAR</span><span>(</span><span class="ͼy">20</span><span>),</span><br/><br/><span>    active </span><span class="ͼ11">BOOLEAN</span><br/><span>);</span></code></pre></div></div></div></div></div></div></div></div><div class=""><div class=""></div></div></div></div></div></div></div></div></pre>

---

## specialties

<pre class="overflow-visible! px-0!" data-start="2715" data-end="2832"><div class="relative w-full mt-4 mb-1"><div class=""><div class="contents"><div class="border border-token-border-light border-radius-3xl corner-superellipse/1.1 rounded-3xl"><div class="relative h-full w-full border-radius-3xl bg-token-bg-elevated-secondary corner-superellipse/1.1 overflow-clip rounded-3xl lxnfua_clipPathFallback"><div class="pointer-events-none absolute inset-x-4 top-12 bottom-4"><div class="pointer-events-none sticky z-40 shrink-0 z-1!"><div class="sticky bg-token-border-light"></div></div></div><div class="relative"><div class="h-full min-h-0 min-w-0"><div class="h-full min-h-0 min-w-0"><div class=""><div class="relative"><div class=""><div class="relative z-0 flex max-w-full"><div id="code-block-viewer" dir="ltr" class="q9tKkq_viewer cm-editor z-10 light:cm-light dark:cm-light flex h-full w-full flex-col items-stretch ͼs ͼ16"><div class="cm-scroller"><pre class="cm-content q9tKkq_readonly m-0"><code><span class="ͼv">CREATE</span><span></span><span class="ͼv">TABLE</span><span> specialties (</span><br/><br/><span>    id BIGSERIAL </span><span class="ͼv">PRIMARY</span><span></span><span class="ͼv">KEY</span><span>,</span><br/><br/><span>    code </span><span class="ͼ11">VARCHAR</span><span>(</span><span class="ͼy">50</span><span>),</span><br/><br/><span>    name </span><span class="ͼ11">VARCHAR</span><span>(</span><span class="ͼy">255</span><span>)</span><br/><span>);</span></code></pre></div></div></div></div></div></div></div></div><div class=""><div class=""></div></div></div></div></div></div></div></div></pre>

---

## icd10_codes

<pre class="overflow-visible! px-0!" data-start="2855" data-end="2971"><div class="relative w-full mt-4 mb-1"><div class=""><div class="contents"><div class="border border-token-border-light border-radius-3xl corner-superellipse/1.1 rounded-3xl"><div class="relative h-full w-full border-radius-3xl bg-token-bg-elevated-secondary corner-superellipse/1.1 overflow-clip rounded-3xl lxnfua_clipPathFallback"><div class="pointer-events-none absolute inset-x-4 top-12 bottom-4"><div class="pointer-events-none sticky z-40 shrink-0 z-1!"><div class="sticky bg-token-border-light"></div></div></div><div class="relative"><div class="h-full min-h-0 min-w-0"><div class="h-full min-h-0 min-w-0"><div class=""><div class="relative"><div class=""><div class="relative z-0 flex max-w-full"><div id="code-block-viewer" dir="ltr" class="q9tKkq_viewer cm-editor z-10 light:cm-light dark:cm-light flex h-full w-full flex-col items-stretch ͼs ͼ16"><div class="cm-scroller"><pre class="cm-content q9tKkq_readonly m-0"><code><span class="ͼv">CREATE</span><span></span><span class="ͼv">TABLE</span><span> icd10_codes (</span><br/><br/><span>    id BIGSERIAL </span><span class="ͼv">PRIMARY</span><span></span><span class="ͼv">KEY</span><span>,</span><br/><br/><span>    code </span><span class="ͼ11">VARCHAR</span><span>(</span><span class="ͼy">20</span><span>),</span><br/><br/><span>    description TEXT</span><br/><span>);</span></code></pre></div></div></div></div></div></div></div></div><div class=""><div class=""></div></div></div></div></div></div></div></div></pre>

---

## service_catalogs

<pre class="overflow-visible! px-0!" data-start="2999" data-end="3184"><div class="relative w-full mt-4 mb-1"><div class=""><div class="contents"><div class="border border-token-border-light border-radius-3xl corner-superellipse/1.1 rounded-3xl"><div class="relative h-full w-full border-radius-3xl bg-token-bg-elevated-secondary corner-superellipse/1.1 overflow-clip rounded-3xl lxnfua_clipPathFallback"><div class="pointer-events-none absolute inset-x-4 top-12 bottom-4"><div class="pointer-events-none sticky z-40 shrink-0 z-1!"><div class="sticky bg-token-border-light"></div></div></div><div class="relative"><div class="h-full min-h-0 min-w-0"><div class="h-full min-h-0 min-w-0"><div class=""><div class="relative"><div class=""><div class="relative z-0 flex max-w-full"><div id="code-block-viewer" dir="ltr" class="q9tKkq_viewer cm-editor z-10 light:cm-light dark:cm-light flex h-full w-full flex-col items-stretch ͼs ͼ16"><div class="cm-scroller"><pre class="cm-content q9tKkq_readonly m-0"><code><span class="ͼv">CREATE</span><span></span><span class="ͼv">TABLE</span><span> service_catalogs (</span><br/><br/><span>    id BIGSERIAL </span><span class="ͼv">PRIMARY</span><span></span><span class="ͼv">KEY</span><span>,</span><br/><br/><span>    service_code </span><span class="ͼ11">VARCHAR</span><span>(</span><span class="ͼy">50</span><span>),</span><br/><br/><span>    service_name </span><span class="ͼ11">VARCHAR</span><span>(</span><span class="ͼy">255</span><span>),</span><br/><br/><span>    price </span><span class="ͼ11">NUMERIC</span><span>(</span><span class="ͼy">18</span><span>,</span><span class="ͼy">2</span><span>),</span><br/><br/><span>    active </span><span class="ͼ11">BOOLEAN</span><br/><span>);</span></code></pre></div></div></div></div></div></div></div></div><div class=""><div class=""></div></div></div></div></div></div></div></div></pre>

---

# 5. PATIENT SERVICE DATABASE

Database:

<pre class="overflow-visible! px-0!" data-start="3233" data-end="3258"><div class="relative w-full mt-4 mb-1"><div class=""><div class="contents"><div class="border border-token-border-light border-radius-3xl corner-superellipse/1.1 rounded-3xl"><div class="relative h-full w-full border-radius-3xl bg-token-bg-elevated-secondary corner-superellipse/1.1 overflow-clip rounded-3xl lxnfua_clipPathFallback"><div class="pointer-events-none absolute inset-x-4 top-12 bottom-4"><div class="pointer-events-none sticky z-40 shrink-0 z-1!"><div class="sticky bg-token-border-light"></div></div></div><div class="relative"><div class="h-full min-h-0 min-w-0"><div class="h-full min-h-0 min-w-0"><div class=""><div class="relative"><div class=""><div class="relative z-0 flex max-w-full"><div id="code-block-viewer" dir="ltr" class="q9tKkq_viewer cm-editor z-10 light:cm-light dark:cm-light flex h-full w-full flex-col items-stretch ͼs ͼ16"><div class="cm-scroller"><pre class="cm-content q9tKkq_readonly m-0"><code><span>his_patient_db</span></code></pre></div></div></div></div></div></div></div></div><div class=""><div class=""></div></div></div></div></div></div></div></div></pre>

---

## patients

<pre class="overflow-visible! px-0!" data-start="3278" data-end="3714"><div class="relative w-full mt-4 mb-1"><div class=""><div class="contents"><div class="border border-token-border-light border-radius-3xl corner-superellipse/1.1 rounded-3xl"><div class="relative h-full w-full border-radius-3xl bg-token-bg-elevated-secondary corner-superellipse/1.1 overflow-clip rounded-3xl lxnfua_clipPathFallback"><div class="pointer-events-none absolute inset-x-4 top-12 bottom-4"><div class="pointer-events-none sticky z-40 shrink-0 z-1!"><div class="sticky bg-token-border-light"></div></div></div><div class="relative"><div class="h-full min-h-0 min-w-0"><div class="h-full min-h-0 min-w-0"><div class=""><div class="relative"><div class=""><div class="relative z-0 flex max-w-full"><div id="code-block-viewer" dir="ltr" class="q9tKkq_viewer cm-editor z-10 light:cm-light dark:cm-light flex h-full w-full flex-col items-stretch ͼs ͼ16"><div class="cm-scroller"><pre class="cm-content q9tKkq_readonly m-0"><code><span class="ͼv">CREATE</span><span></span><span class="ͼv">TABLE</span><span> patients (</span><br/><br/><span>    id BIGSERIAL </span><span class="ͼv">PRIMARY</span><span></span><span class="ͼv">KEY</span><span>,</span><br/><br/><span>    patient_code </span><span class="ͼ11">VARCHAR</span><span>(</span><span class="ͼy">50</span><span>) </span><span class="ͼv">UNIQUE</span><span>,</span><br/><br/><span>    user_account_id BIGINT,</span><br/><br/><span>    full_name </span><span class="ͼ11">VARCHAR</span><span>(</span><span class="ͼy">255</span><span>),</span><br/><br/><span>    gender </span><span class="ͼ11">VARCHAR</span><span>(</span><span class="ͼy">20</span><span>),</span><br/><br/><span>    date_of_birth </span><span class="ͼ11">DATE</span><span>,</span><br/><br/><span>    phone </span><span class="ͼ11">VARCHAR</span><span>(</span><span class="ͼy">20</span><span>),</span><br/><br/><span>    email </span><span class="ͼ11">VARCHAR</span><span>(</span><span class="ͼy">255</span><span>),</span><br/><br/><span>    national_id </span><span class="ͼ11">VARCHAR</span><span>(</span><span class="ͼy">20</span><span>),</span><br/><br/><span>    insurance_number </span><span class="ͼ11">VARCHAR</span><span>(</span><span class="ͼy">50</span><span>),</span><br/><br/><span>    blood_group </span><span class="ͼ11">VARCHAR</span><span>(</span><span class="ͼy">10</span><span>),</span><br/><br/><span>    status </span><span class="ͼ11">VARCHAR</span><span>(</span><span class="ͼy">50</span><span>),</span><br/><br/><span>    created_at </span><span class="ͼ11">TIMESTAMP</span><span>,</span><br/><br/><span>    updated_at </span><span class="ͼ11">TIMESTAMP</span><br/><span>);</span></code></pre></div></div></div></div></div></div></div></div><div class=""><div class=""></div></div></div></div></div></div></div></div></pre>

Status:

<pre class="overflow-visible! px-0!" data-start="3725" data-end="3775"><div class="relative w-full mt-4 mb-1"><div class=""><div class="contents"><div class="relative"><div class="h-full min-h-0 min-w-0"><div class="h-full min-h-0 min-w-0"><div class="border border-token-border-light border-radius-3xl corner-superellipse/1.1 rounded-3xl"><div class="h-full w-full border-radius-3xl bg-token-bg-elevated-secondary corner-superellipse/1.1 overflow-clip rounded-3xl lxnfua_clipPathFallback"><div class="pointer-events-none absolute end-1.5 top-1 z-2 md:end-2 md:top-1"></div><div class="relative"><div class="pe-11 pt-3"><div class="relative z-0 flex max-w-full"><div id="code-block-viewer" dir="ltr" class="q9tKkq_viewer cm-editor z-10 light:cm-light dark:cm-light flex h-full w-full flex-col items-stretch ͼs ͼ16"><div class="cm-scroller"><pre class="cm-content q9tKkq_readonly m-0"><code><span>PENDING_SETUP</span><br/><span>ACTIVE</span><br/><span>INACTIVE</span><br/><span>DECEASED</span></code></pre></div></div></div></div></div></div></div></div></div><div class=""><div class=""></div></div></div></div></div></div></pre>

---

## patient_addresses

<pre class="overflow-visible! px-0!" data-start="3804" data-end="4008"><div class="relative w-full mt-4 mb-1"><div class=""><div class="contents"><div class="border border-token-border-light border-radius-3xl corner-superellipse/1.1 rounded-3xl"><div class="relative h-full w-full border-radius-3xl bg-token-bg-elevated-secondary corner-superellipse/1.1 overflow-clip rounded-3xl lxnfua_clipPathFallback"><div class="pointer-events-none absolute inset-x-4 top-12 bottom-4"><div class="pointer-events-none sticky z-40 shrink-0 z-1!"><div class="sticky bg-token-border-light"></div></div></div><div class="relative"><div class="h-full min-h-0 min-w-0"><div class="h-full min-h-0 min-w-0"><div class=""><div class="relative"><div class=""><div class="relative z-0 flex max-w-full"><div id="code-block-viewer" dir="ltr" class="q9tKkq_viewer cm-editor z-10 light:cm-light dark:cm-light flex h-full w-full flex-col items-stretch ͼs ͼ16"><div class="cm-scroller"><pre class="cm-content q9tKkq_readonly m-0"><code><span class="ͼv">CREATE</span><span></span><span class="ͼv">TABLE</span><span> patient_addresses (</span><br/><br/><span>    id BIGSERIAL </span><span class="ͼv">PRIMARY</span><span></span><span class="ͼv">KEY</span><span>,</span><br/><br/><span>    patient_id BIGINT,</span><br/><br/><span>    province </span><span class="ͼ11">VARCHAR</span><span>(</span><span class="ͼy">100</span><span>),</span><br/><br/><span>    district </span><span class="ͼ11">VARCHAR</span><span>(</span><span class="ͼy">100</span><span>),</span><br/><br/><span>    ward </span><span class="ͼ11">VARCHAR</span><span>(</span><span class="ͼy">100</span><span>),</span><br/><br/><span>    address_line TEXT</span><br/><span>);</span></code></pre></div></div></div></div></div></div></div></div><div class=""><div class=""></div></div></div></div></div></div></div></div></pre>

---

## emergency_contacts

<pre class="overflow-visible! px-0!" data-start="4038" data-end="4227"><div class="relative w-full mt-4 mb-1"><div class=""><div class="contents"><div class="border border-token-border-light border-radius-3xl corner-superellipse/1.1 rounded-3xl"><div class="relative h-full w-full border-radius-3xl bg-token-bg-elevated-secondary corner-superellipse/1.1 overflow-clip rounded-3xl lxnfua_clipPathFallback"><div class="pointer-events-none absolute inset-x-4 top-12 bottom-4"><div class="pointer-events-none sticky z-40 shrink-0 z-1!"><div class="sticky bg-token-border-light"></div></div></div><div class="relative"><div class="h-full min-h-0 min-w-0"><div class="h-full min-h-0 min-w-0"><div class=""><div class="relative"><div class=""><div class="relative z-0 flex max-w-full"><div id="code-block-viewer" dir="ltr" class="q9tKkq_viewer cm-editor z-10 light:cm-light dark:cm-light flex h-full w-full flex-col items-stretch ͼs ͼ16"><div class="cm-scroller"><pre class="cm-content q9tKkq_readonly m-0"><code><span class="ͼv">CREATE</span><span></span><span class="ͼv">TABLE</span><span> emergency_contacts (</span><br/><br/><span>    id BIGSERIAL </span><span class="ͼv">PRIMARY</span><span></span><span class="ͼv">KEY</span><span>,</span><br/><br/><span>    patient_id BIGINT,</span><br/><br/><span>    contact_name </span><span class="ͼ11">VARCHAR</span><span>(</span><span class="ͼy">255</span><span>),</span><br/><br/><span>    relationship </span><span class="ͼ11">VARCHAR</span><span>(</span><span class="ͼy">100</span><span>),</span><br/><br/><span>    phone </span><span class="ͼ11">VARCHAR</span><span>(</span><span class="ͼy">20</span><span>)</span><br/><span>);</span></code></pre></div></div></div></div></div></div></div></div><div class=""><div class=""></div></div></div></div></div></div></div></div></pre>

---

## patient_insurances

<pre class="overflow-visible! px-0!" data-start="4257" data-end="4471"><div class="relative w-full mt-4 mb-1"><div class=""><div class="contents"><div class="border border-token-border-light border-radius-3xl corner-superellipse/1.1 rounded-3xl"><div class="relative h-full w-full border-radius-3xl bg-token-bg-elevated-secondary corner-superellipse/1.1 overflow-clip rounded-3xl lxnfua_clipPathFallback"><div class="pointer-events-none absolute inset-x-4 top-12 bottom-4"><div class="pointer-events-none sticky z-40 shrink-0 z-1!"><div class="sticky bg-token-border-light"></div></div></div><div class="relative"><div class="h-full min-h-0 min-w-0"><div class="h-full min-h-0 min-w-0"><div class=""><div class="relative"><div class=""><div class="relative z-0 flex max-w-full"><div id="code-block-viewer" dir="ltr" class="q9tKkq_viewer cm-editor z-10 light:cm-light dark:cm-light flex h-full w-full flex-col items-stretch ͼs ͼ16"><div class="cm-scroller"><pre class="cm-content q9tKkq_readonly m-0"><code><span class="ͼv">CREATE</span><span></span><span class="ͼv">TABLE</span><span> patient_insurances (</span><br/><br/><span>    id BIGSERIAL </span><span class="ͼv">PRIMARY</span><span></span><span class="ͼv">KEY</span><span>,</span><br/><br/><span>    patient_id BIGINT,</span><br/><br/><span>    insurance_provider </span><span class="ͼ11">VARCHAR</span><span>(</span><span class="ͼy">255</span><span>),</span><br/><br/><span>    policy_number </span><span class="ͼ11">VARCHAR</span><span>(</span><span class="ͼy">100</span><span>),</span><br/><br/><span>    valid_from </span><span class="ͼ11">DATE</span><span>,</span><br/><br/><span>    valid_to </span><span class="ͼ11">DATE</span><br/><span>);</span></code></pre></div></div></div></div></div></div></div></div><div class=""><div class=""></div></div></div></div></div></div></div></div></pre>

---

# 6. DOCTOR SCHEDULE DATABASE

Database:

<pre class="overflow-visible! px-0!" data-start="4520" data-end="4546"><div class="relative w-full mt-4 mb-1"><div class=""><div class="contents"><div class="border border-token-border-light border-radius-3xl corner-superellipse/1.1 rounded-3xl"><div class="relative h-full w-full border-radius-3xl bg-token-bg-elevated-secondary corner-superellipse/1.1 overflow-clip rounded-3xl lxnfua_clipPathFallback"><div class="pointer-events-none absolute inset-x-4 top-12 bottom-4"><div class="pointer-events-none sticky z-40 shrink-0 z-1!"><div class="sticky bg-token-border-light"></div></div></div><div class="relative"><div class="h-full min-h-0 min-w-0"><div class="h-full min-h-0 min-w-0"><div class=""><div class="relative"><div class=""><div class="relative z-0 flex max-w-full"><div id="code-block-viewer" dir="ltr" class="q9tKkq_viewer cm-editor z-10 light:cm-light dark:cm-light flex h-full w-full flex-col items-stretch ͼs ͼ16"><div class="cm-scroller"><pre class="cm-content q9tKkq_readonly m-0"><code><span>his_schedule_db</span></code></pre></div></div></div></div></div></div></div></div><div class=""><div class=""></div></div></div></div></div></div></div></div></pre>

---

## doctor_schedules

<pre class="overflow-visible! px-0!" data-start="4574" data-end="4804"><div class="relative w-full mt-4 mb-1"><div class=""><div class="contents"><div class="border border-token-border-light border-radius-3xl corner-superellipse/1.1 rounded-3xl"><div class="relative h-full w-full border-radius-3xl bg-token-bg-elevated-secondary corner-superellipse/1.1 overflow-clip rounded-3xl lxnfua_clipPathFallback"><div class="pointer-events-none absolute inset-x-4 top-12 bottom-4"><div class="pointer-events-none sticky z-40 shrink-0 z-1!"><div class="sticky bg-token-border-light"></div></div></div><div class="relative"><div class="h-full min-h-0 min-w-0"><div class="h-full min-h-0 min-w-0"><div class=""><div class="relative"><div class=""><div class="relative z-0 flex max-w-full"><div id="code-block-viewer" dir="ltr" class="q9tKkq_viewer cm-editor z-10 light:cm-light dark:cm-light flex h-full w-full flex-col items-stretch ͼs ͼ16"><div class="cm-scroller"><pre class="cm-content q9tKkq_readonly m-0"><code><span class="ͼv">CREATE</span><span></span><span class="ͼv">TABLE</span><span> doctor_schedules (</span><br/><br/><span>    id BIGSERIAL </span><span class="ͼv">PRIMARY</span><span></span><span class="ͼv">KEY</span><span>,</span><br/><br/><span>    doctor_id BIGINT,</span><br/><br/><span>    room_id BIGINT,</span><br/><br/><span>    work_date </span><span class="ͼ11">DATE</span><span>,</span><br/><br/><span>    start_time </span><span class="ͼ11">TIME</span><span>,</span><br/><br/><span>    end_time </span><span class="ͼ11">TIME</span><span>,</span><br/><br/><span>    max_patients </span><span class="ͼ11">INTEGER</span><span>,</span><br/><br/><span>    active </span><span class="ͼ11">BOOLEAN</span><br/><span>);</span></code></pre></div></div></div></div></div></div></div></div><div class=""><div class=""></div></div></div></div></div></div></div></div></pre>

---

## doctor_leaves

<pre class="overflow-visible! px-0!" data-start="4829" data-end="4964"><div class="relative w-full mt-4 mb-1"><div class=""><div class="contents"><div class="border border-token-border-light border-radius-3xl corner-superellipse/1.1 rounded-3xl"><div class="relative h-full w-full border-radius-3xl bg-token-bg-elevated-secondary corner-superellipse/1.1 overflow-clip rounded-3xl lxnfua_clipPathFallback"><div class="pointer-events-none absolute inset-x-4 top-12 bottom-4"><div class="pointer-events-none sticky z-40 shrink-0 z-1!"><div class="sticky bg-token-border-light"></div></div></div><div class="relative"><div class="h-full min-h-0 min-w-0"><div class="h-full min-h-0 min-w-0"><div class=""><div class="relative"><div class=""><div class="relative z-0 flex max-w-full"><div id="code-block-viewer" dir="ltr" class="q9tKkq_viewer cm-editor z-10 light:cm-light dark:cm-light flex h-full w-full flex-col items-stretch ͼs ͼ16"><div class="cm-scroller"><pre class="cm-content q9tKkq_readonly m-0"><code><span class="ͼv">CREATE</span><span></span><span class="ͼv">TABLE</span><span> doctor_leaves (</span><br/><br/><span>    id BIGSERIAL </span><span class="ͼv">PRIMARY</span><span></span><span class="ͼv">KEY</span><span>,</span><br/><br/><span>    doctor_id BIGINT,</span><br/><br/><span>    leave_date </span><span class="ͼ11">DATE</span><span>,</span><br/><br/><span>    reason TEXT</span><br/><span>);</span></code></pre></div></div></div></div></div></div></div></div><div class=""><div class=""></div></div></div></div></div></div></div></div></pre>

---

# 7. APPOINTMENT DATABASE

Database:

<pre class="overflow-visible! px-0!" data-start="5009" data-end="5038"><div class="relative w-full mt-4 mb-1"><div class=""><div class="contents"><div class="border border-token-border-light border-radius-3xl corner-superellipse/1.1 rounded-3xl"><div class="relative h-full w-full border-radius-3xl bg-token-bg-elevated-secondary corner-superellipse/1.1 overflow-clip rounded-3xl lxnfua_clipPathFallback"><div class="pointer-events-none absolute inset-x-4 top-12 bottom-4"><div class="pointer-events-none sticky z-40 shrink-0 z-1!"><div class="sticky bg-token-border-light"></div></div></div><div class="relative"><div class="h-full min-h-0 min-w-0"><div class="h-full min-h-0 min-w-0"><div class=""><div class="relative"><div class=""><div class="relative z-0 flex max-w-full"><div id="code-block-viewer" dir="ltr" class="q9tKkq_viewer cm-editor z-10 light:cm-light dark:cm-light flex h-full w-full flex-col items-stretch ͼs ͼ16"><div class="cm-scroller"><pre class="cm-content q9tKkq_readonly m-0"><code><span>his_appointment_db</span></code></pre></div></div></div></div></div></div></div></div><div class=""><div class=""></div></div></div></div></div></div></div></div></pre>

---

## appointments

<pre class="overflow-visible! px-0!" data-start="5062" data-end="5359"><div class="relative w-full mt-4 mb-1"><div class=""><div class="contents"><div class="border border-token-border-light border-radius-3xl corner-superellipse/1.1 rounded-3xl"><div class="relative h-full w-full border-radius-3xl bg-token-bg-elevated-secondary corner-superellipse/1.1 overflow-clip rounded-3xl lxnfua_clipPathFallback"><div class="pointer-events-none absolute inset-x-4 top-12 bottom-4"><div class="pointer-events-none sticky z-40 shrink-0 z-1!"><div class="sticky bg-token-border-light"></div></div></div><div class="relative"><div class="h-full min-h-0 min-w-0"><div class="h-full min-h-0 min-w-0"><div class=""><div class="relative"><div class=""><div class="relative z-0 flex max-w-full"><div id="code-block-viewer" dir="ltr" class="q9tKkq_viewer cm-editor z-10 light:cm-light dark:cm-light flex h-full w-full flex-col items-stretch ͼs ͼ16"><div class="cm-scroller"><pre class="cm-content q9tKkq_readonly m-0"><code><span class="ͼv">CREATE</span><span></span><span class="ͼv">TABLE</span><span> appointments (</span><br/><br/><span>    id BIGSERIAL </span><span class="ͼv">PRIMARY</span><span></span><span class="ͼv">KEY</span><span>,</span><br/><br/><span>    appointment_code </span><span class="ͼ11">VARCHAR</span><span>(</span><span class="ͼy">50</span><span>),</span><br/><br/><span>    patient_id BIGINT,</span><br/><br/><span>    doctor_id BIGINT,</span><br/><br/><span>    schedule_id BIGINT,</span><br/><br/><span>    appointment_date </span><span class="ͼ11">DATE</span><span>,</span><br/><br/><span>    slot_time </span><span class="ͼ11">TIME</span><span>,</span><br/><br/><span>    reason TEXT,</span><br/><br/><span>    status </span><span class="ͼ11">VARCHAR</span><span>(</span><span class="ͼy">50</span><span>),</span><br/><br/><span>    created_at </span><span class="ͼ11">TIMESTAMP</span><br/><span>);</span></code></pre></div></div></div></div></div></div></div></div><div class=""><div class=""></div></div></div></div></div></div></div></div></pre>

Status:

<pre class="overflow-visible! px-0!" data-start="5370" data-end="5438"><div class="relative w-full mt-4 mb-1"><div class=""><div class="contents"><div class="relative"><div class="h-full min-h-0 min-w-0"><div class="h-full min-h-0 min-w-0"><div class="border border-token-border-light border-radius-3xl corner-superellipse/1.1 rounded-3xl"><div class="h-full w-full border-radius-3xl bg-token-bg-elevated-secondary corner-superellipse/1.1 overflow-clip rounded-3xl lxnfua_clipPathFallback"><div class="pointer-events-none absolute end-1.5 top-1 z-2 md:end-2 md:top-1"></div><div class="relative"><div class="pe-11 pt-3"><div class="relative z-0 flex max-w-full"><div id="code-block-viewer" dir="ltr" class="q9tKkq_viewer cm-editor z-10 light:cm-light dark:cm-light flex h-full w-full flex-col items-stretch ͼs ͼ16"><div class="cm-scroller"><pre class="cm-content q9tKkq_readonly m-0"><code><span>PENDING</span><br/><span>CONFIRMED</span><br/><span>CHECKED_IN</span><br/><span>COMPLETED</span><br/><span>CANCELLED</span><br/><span>NO_SHOW</span></code></pre></div></div></div></div></div></div></div></div></div><div class=""><div class=""></div></div></div></div></div></div></pre>

---

# 8. QUEUE DATABASE

Database:

<pre class="overflow-visible! px-0!" data-start="5477" data-end="5500"><div class="relative w-full mt-4 mb-1"><div class=""><div class="contents"><div class="border border-token-border-light border-radius-3xl corner-superellipse/1.1 rounded-3xl"><div class="relative h-full w-full border-radius-3xl bg-token-bg-elevated-secondary corner-superellipse/1.1 overflow-clip rounded-3xl lxnfua_clipPathFallback"><div class="pointer-events-none absolute inset-x-4 top-12 bottom-4"><div class="pointer-events-none sticky z-40 shrink-0 z-1!"><div class="sticky bg-token-border-light"></div></div></div><div class="relative"><div class="h-full min-h-0 min-w-0"><div class="h-full min-h-0 min-w-0"><div class=""><div class="relative"><div class=""><div class="relative z-0 flex max-w-full"><div id="code-block-viewer" dir="ltr" class="q9tKkq_viewer cm-editor z-10 light:cm-light dark:cm-light flex h-full w-full flex-col items-stretch ͼs ͼ16"><div class="cm-scroller"><pre class="cm-content q9tKkq_readonly m-0"><code><span>his_queue_db</span></code></pre></div></div></div></div></div></div></div></div><div class=""><div class=""></div></div></div></div></div></div></div></div></pre>

---

## queue_tickets

<pre class="overflow-visible! px-0!" data-start="5525" data-end="5817"><div class="relative w-full mt-4 mb-1"><div class=""><div class="contents"><div class="border border-token-border-light border-radius-3xl corner-superellipse/1.1 rounded-3xl"><div class="relative h-full w-full border-radius-3xl bg-token-bg-elevated-secondary corner-superellipse/1.1 overflow-clip rounded-3xl lxnfua_clipPathFallback"><div class="pointer-events-none absolute inset-x-4 top-12 bottom-4"><div class="pointer-events-none sticky z-40 shrink-0 z-1!"><div class="sticky bg-token-border-light"></div></div></div><div class="relative"><div class="h-full min-h-0 min-w-0"><div class="h-full min-h-0 min-w-0"><div class=""><div class="relative"><div class=""><div class="relative z-0 flex max-w-full"><div id="code-block-viewer" dir="ltr" class="q9tKkq_viewer cm-editor z-10 light:cm-light dark:cm-light flex h-full w-full flex-col items-stretch ͼs ͼ16"><div class="cm-scroller"><pre class="cm-content q9tKkq_readonly m-0"><code><span class="ͼv">CREATE</span><span></span><span class="ͼv">TABLE</span><span> queue_tickets (</span><br/><br/><span>    id BIGSERIAL </span><span class="ͼv">PRIMARY</span><span></span><span class="ͼv">KEY</span><span>,</span><br/><br/><span>    ticket_number </span><span class="ͼ11">VARCHAR</span><span>(</span><span class="ͼy">50</span><span>),</span><br/><br/><span>    appointment_id BIGINT,</span><br/><br/><span>    patient_id BIGINT,</span><br/><br/><span>    doctor_id BIGINT,</span><br/><br/><span>    priority </span><span class="ͼ11">INTEGER</span><span>,</span><br/><br/><span>    queue_status </span><span class="ͼ11">VARCHAR</span><span>(</span><span class="ͼy">50</span><span>),</span><br/><br/><span>    called_time </span><span class="ͼ11">TIMESTAMP</span><span>,</span><br/><br/><span>    completed_time </span><span class="ͼ11">TIMESTAMP</span><br/><span>);</span></code></pre></div></div></div></div></div></div></div></div><div class=""><div class=""></div></div></div></div></div></div></div></div></pre>

Priority:

<pre class="overflow-visible! px-0!" data-start="5830" data-end="5891"><div class="relative w-full mt-4 mb-1"><div class=""><div class="contents"><div class="relative"><div class="h-full min-h-0 min-w-0"><div class="h-full min-h-0 min-w-0"><div class="border border-token-border-light border-radius-3xl corner-superellipse/1.1 rounded-3xl"><div class="h-full w-full border-radius-3xl bg-token-bg-elevated-secondary corner-superellipse/1.1 overflow-clip rounded-3xl lxnfua_clipPathFallback"><div class="pointer-events-none absolute end-1.5 top-1 z-2 md:end-2 md:top-1"></div><div class="relative"><div class="pe-11 pt-3"><div class="relative z-0 flex max-w-full"><div id="code-block-viewer" dir="ltr" class="q9tKkq_viewer cm-editor z-10 light:cm-light dark:cm-light flex h-full w-full flex-col items-stretch ͼs ͼ16"><div class="cm-scroller"><pre class="cm-content q9tKkq_readonly m-0"><code><span>1 = Emergency</span><br/><span>2 = Elderly</span><br/><span>3 = Pregnant</span><br/><span>4 = Normal</span></code></pre></div></div></div></div></div></div></div></div></div><div class=""><div class=""></div></div></div></div></div></div></pre>

---

# 9. EMR DATABASE

Database:

<pre class="overflow-visible! px-0!" data-start="5928" data-end="5949"><div class="relative w-full mt-4 mb-1"><div class=""><div class="contents"><div class="border border-token-border-light border-radius-3xl corner-superellipse/1.1 rounded-3xl"><div class="relative h-full w-full border-radius-3xl bg-token-bg-elevated-secondary corner-superellipse/1.1 overflow-clip rounded-3xl lxnfua_clipPathFallback"><div class="pointer-events-none absolute inset-x-4 top-12 bottom-4"><div class="pointer-events-none sticky z-40 shrink-0 z-1!"><div class="sticky bg-token-border-light"></div></div></div><div class="relative"><div class="h-full min-h-0 min-w-0"><div class="h-full min-h-0 min-w-0"><div class=""><div class="relative"><div class=""><div class="relative z-0 flex max-w-full"><div id="code-block-viewer" dir="ltr" class="q9tKkq_viewer cm-editor z-10 light:cm-light dark:cm-light flex h-full w-full flex-col items-stretch ͼs ͼ16"><div class="cm-scroller"><pre class="cm-content q9tKkq_readonly m-0"><code><span>his_emr_db</span></code></pre></div></div></div></div></div></div></div></div><div class=""><div class=""></div></div></div></div></div></div></div></div></pre>

---

## encounters

<pre class="overflow-visible! px-0!" data-start="5971" data-end="6262"><div class="relative w-full mt-4 mb-1"><div class=""><div class="contents"><div class="border border-token-border-light border-radius-3xl corner-superellipse/1.1 rounded-3xl"><div class="relative h-full w-full border-radius-3xl bg-token-bg-elevated-secondary corner-superellipse/1.1 overflow-clip rounded-3xl lxnfua_clipPathFallback"><div class="pointer-events-none absolute inset-x-4 top-12 bottom-4"><div class="pointer-events-none sticky z-40 shrink-0 z-1!"><div class="sticky bg-token-border-light"></div></div></div><div class="relative"><div class="h-full min-h-0 min-w-0"><div class="h-full min-h-0 min-w-0"><div class=""><div class="relative"><div class=""><div class="relative z-0 flex max-w-full"><div id="code-block-viewer" dir="ltr" class="q9tKkq_viewer cm-editor z-10 light:cm-light dark:cm-light flex h-full w-full flex-col items-stretch ͼs ͼ16"><div class="cm-scroller"><pre class="cm-content q9tKkq_readonly m-0"><code><span class="ͼv">CREATE</span><span></span><span class="ͼv">TABLE</span><span> encounters (</span><br/><br/><span>    id BIGSERIAL </span><span class="ͼv">PRIMARY</span><span></span><span class="ͼv">KEY</span><span>,</span><br/><br/><span>    encounter_number </span><span class="ͼ11">VARCHAR</span><span>(</span><span class="ͼy">50</span><span>),</span><br/><br/><span>    patient_id BIGINT,</span><br/><br/><span>    doctor_id BIGINT,</span><br/><br/><span>    appointment_id BIGINT,</span><br/><br/><span>    encounter_date </span><span class="ͼ11">TIMESTAMP</span><span>,</span><br/><br/><span>    chief_complaint TEXT,</span><br/><br/><span>    diagnosis_summary TEXT,</span><br/><br/><span>    status </span><span class="ͼ11">VARCHAR</span><span>(</span><span class="ͼy">50</span><span>)</span><br/><span>);</span></code></pre></div></div></div></div></div></div></div></div><div class=""><div class=""></div></div></div></div></div></div></div></div></pre>

---

## vital_signs

<pre class="overflow-visible! px-0!" data-start="6285" data-end="6597"><div class="relative w-full mt-4 mb-1"><div class=""><div class="contents"><div class="border border-token-border-light border-radius-3xl corner-superellipse/1.1 rounded-3xl"><div class="relative h-full w-full border-radius-3xl bg-token-bg-elevated-secondary corner-superellipse/1.1 overflow-clip rounded-3xl lxnfua_clipPathFallback"><div class="pointer-events-none absolute inset-x-4 top-12 bottom-4"><div class="pointer-events-none sticky z-40 shrink-0 z-1!"><div class="sticky bg-token-border-light"></div></div></div><div class="relative"><div class="h-full min-h-0 min-w-0"><div class="h-full min-h-0 min-w-0"><div class=""><div class="relative"><div class=""><div class="relative z-0 flex max-w-full"><div id="code-block-viewer" dir="ltr" class="q9tKkq_viewer cm-editor z-10 light:cm-light dark:cm-light flex h-full w-full flex-col items-stretch ͼs ͼ16"><div class="cm-scroller"><pre class="cm-content q9tKkq_readonly m-0"><code><span class="ͼv">CREATE</span><span></span><span class="ͼv">TABLE</span><span> vital_signs (</span><br/><br/><span>    id BIGSERIAL </span><span class="ͼv">PRIMARY</span><span></span><span class="ͼv">KEY</span><span>,</span><br/><br/><span>    encounter_id BIGINT,</span><br/><br/><span>    height_cm </span><span class="ͼ11">NUMERIC</span><span>(</span><span class="ͼy">5</span><span>,</span><span class="ͼy">2</span><span>),</span><br/><br/><span>    weight_kg </span><span class="ͼ11">NUMERIC</span><span>(</span><span class="ͼy">5</span><span>,</span><span class="ͼy">2</span><span>),</span><br/><br/><span>    bmi </span><span class="ͼ11">NUMERIC</span><span>(</span><span class="ͼy">5</span><span>,</span><span class="ͼy">2</span><span>),</span><br/><br/><span>    temperature </span><span class="ͼ11">NUMERIC</span><span>(</span><span class="ͼy">4</span><span>,</span><span class="ͼy">2</span><span>),</span><br/><br/><span>    pulse </span><span class="ͼ11">INTEGER</span><span>,</span><br/><br/><span>    respiratory_rate </span><span class="ͼ11">INTEGER</span><span>,</span><br/><br/><span>    systolic_bp </span><span class="ͼ11">INTEGER</span><span>,</span><br/><br/><span>    diastolic_bp </span><span class="ͼ11">INTEGER</span><br/><span>);</span></code></pre></div></div></div></div></div></div></div></div><div class=""><div class=""></div></div></div></div></div></div></div></div></pre>

---

## diagnoses

<pre class="overflow-visible! px-0!" data-start="6618" data-end="6802"><div class="relative w-full mt-4 mb-1"><div class=""><div class="contents"><div class="border border-token-border-light border-radius-3xl corner-superellipse/1.1 rounded-3xl"><div class="relative h-full w-full border-radius-3xl bg-token-bg-elevated-secondary corner-superellipse/1.1 overflow-clip rounded-3xl lxnfua_clipPathFallback"><div class="pointer-events-none absolute inset-x-4 top-12 bottom-4"><div class="pointer-events-none sticky z-40 shrink-0 z-1!"><div class="sticky bg-token-border-light"></div></div></div><div class="relative"><div class="h-full min-h-0 min-w-0"><div class="h-full min-h-0 min-w-0"><div class=""><div class="relative"><div class=""><div class="relative z-0 flex max-w-full"><div id="code-block-viewer" dir="ltr" class="q9tKkq_viewer cm-editor z-10 light:cm-light dark:cm-light flex h-full w-full flex-col items-stretch ͼs ͼ16"><div class="cm-scroller"><pre class="cm-content q9tKkq_readonly m-0"><code><span class="ͼv">CREATE</span><span></span><span class="ͼv">TABLE</span><span> diagnoses (</span><br/><br/><span>    id BIGSERIAL </span><span class="ͼv">PRIMARY</span><span></span><span class="ͼv">KEY</span><span>,</span><br/><br/><span>    encounter_id BIGINT,</span><br/><br/><span>    icd10_code </span><span class="ͼ11">VARCHAR</span><span>(</span><span class="ͼy">20</span><span>),</span><br/><br/><span>    diagnosis_name </span><span class="ͼ11">VARCHAR</span><span>(</span><span class="ͼy">255</span><span>),</span><br/><br/><span>    primary_flag </span><span class="ͼ11">BOOLEAN</span><br/><span>);</span></code></pre></div></div></div></div></div></div></div></div><div class=""><div class=""></div></div></div></div></div></div></div></div></pre>

---

## clinical_notes

<pre class="overflow-visible! px-0!" data-start="6828" data-end="6974"><div class="relative w-full mt-4 mb-1"><div class=""><div class="contents"><div class="border border-token-border-light border-radius-3xl corner-superellipse/1.1 rounded-3xl"><div class="relative h-full w-full border-radius-3xl bg-token-bg-elevated-secondary corner-superellipse/1.1 overflow-clip rounded-3xl lxnfua_clipPathFallback"><div class="pointer-events-none absolute inset-x-4 top-12 bottom-4"><div class="pointer-events-none sticky z-40 shrink-0 z-1!"><div class="sticky bg-token-border-light"></div></div></div><div class="relative"><div class="h-full min-h-0 min-w-0"><div class="h-full min-h-0 min-w-0"><div class=""><div class="relative"><div class=""><div class="relative z-0 flex max-w-full"><div id="code-block-viewer" dir="ltr" class="q9tKkq_viewer cm-editor z-10 light:cm-light dark:cm-light flex h-full w-full flex-col items-stretch ͼs ͼ16"><div class="cm-scroller"><pre class="cm-content q9tKkq_readonly m-0"><code><span class="ͼv">CREATE</span><span></span><span class="ͼv">TABLE</span><span> clinical_notes (</span><br/><br/><span>    id BIGSERIAL </span><span class="ͼv">PRIMARY</span><span></span><span class="ͼv">KEY</span><span>,</span><br/><br/><span>    encounter_id BIGINT,</span><br/><br/><span>    note_type </span><span class="ͼ11">VARCHAR</span><span>(</span><span class="ͼy">50</span><span>),</span><br/><br/><span>    content TEXT</span><br/><span>);</span></code></pre></div></div></div></div></div></div></div></div><div class=""><div class=""></div></div></div></div></div></div></div></div></pre>

---

# 10. PRESCRIPTION DATABASE

## prescriptions

<pre class="overflow-visible! px-0!" data-start="7028" data-end="7258"><div class="relative w-full mt-4 mb-1"><div class=""><div class="contents"><div class="border border-token-border-light border-radius-3xl corner-superellipse/1.1 rounded-3xl"><div class="relative h-full w-full border-radius-3xl bg-token-bg-elevated-secondary corner-superellipse/1.1 overflow-clip rounded-3xl lxnfua_clipPathFallback"><div class="pointer-events-none absolute inset-x-4 top-12 bottom-4"><div class="pointer-events-none sticky z-40 shrink-0 z-1!"><div class="sticky bg-token-border-light"></div></div></div><div class="relative"><div class="h-full min-h-0 min-w-0"><div class="h-full min-h-0 min-w-0"><div class=""><div class="relative"><div class=""><div class="relative z-0 flex max-w-full"><div id="code-block-viewer" dir="ltr" class="q9tKkq_viewer cm-editor z-10 light:cm-light dark:cm-light flex h-full w-full flex-col items-stretch ͼs ͼ16"><div class="cm-scroller"><pre class="cm-content q9tKkq_readonly m-0"><code><span class="ͼv">CREATE</span><span></span><span class="ͼv">TABLE</span><span> prescriptions (</span><br/><br/><span>    id BIGSERIAL </span><span class="ͼv">PRIMARY</span><span></span><span class="ͼv">KEY</span><span>,</span><br/><br/><span>    prescription_no </span><span class="ͼ11">VARCHAR</span><span>(</span><span class="ͼy">50</span><span>),</span><br/><br/><span>    encounter_id BIGINT,</span><br/><br/><span>    doctor_id BIGINT,</span><br/><br/><span>    patient_id BIGINT,</span><br/><br/><span>    status </span><span class="ͼ11">VARCHAR</span><span>(</span><span class="ͼy">50</span><span>),</span><br/><br/><span>    issued_at </span><span class="ͼ11">TIMESTAMP</span><br/><span>);</span></code></pre></div></div></div></div></div></div></div></div><div class=""><div class=""></div></div></div></div></div></div></div></div></pre>

---

## prescription_items

<pre class="overflow-visible! px-0!" data-start="7288" data-end="7549"><div class="relative w-full mt-4 mb-1"><div class=""><div class="contents"><div class="border border-token-border-light border-radius-3xl corner-superellipse/1.1 rounded-3xl"><div class="relative h-full w-full border-radius-3xl bg-token-bg-elevated-secondary corner-superellipse/1.1 overflow-clip rounded-3xl lxnfua_clipPathFallback"><div class="pointer-events-none absolute inset-x-4 top-12 bottom-4"><div class="pointer-events-none sticky z-40 shrink-0 z-1!"><div class="sticky bg-token-border-light"></div></div></div><div class="relative"><div class="h-full min-h-0 min-w-0"><div class="h-full min-h-0 min-w-0"><div class=""><div class="relative"><div class=""><div class="relative z-0 flex max-w-full"><div id="code-block-viewer" dir="ltr" class="q9tKkq_viewer cm-editor z-10 light:cm-light dark:cm-light flex h-full w-full flex-col items-stretch ͼs ͼ16"><div class="cm-scroller"><pre class="cm-content q9tKkq_readonly m-0"><code><span class="ͼv">CREATE</span><span></span><span class="ͼv">TABLE</span><span> prescription_items (</span><br/><br/><span>    id BIGSERIAL </span><span class="ͼv">PRIMARY</span><span></span><span class="ͼv">KEY</span><span>,</span><br/><br/><span>    prescription_id BIGINT,</span><br/><br/><span>    medicine_id BIGINT,</span><br/><br/><span>    dosage </span><span class="ͼ11">VARCHAR</span><span>(</span><span class="ͼy">100</span><span>),</span><br/><br/><span>    frequency </span><span class="ͼ11">VARCHAR</span><span>(</span><span class="ͼy">100</span><span>),</span><br/><br/><span>    duration_days </span><span class="ͼ11">INTEGER</span><span>,</span><br/><br/><span>    quantity </span><span class="ͼ11">INTEGER</span><span>,</span><br/><br/><span>    instructions TEXT</span><br/><span>);</span></code></pre></div></div></div></div></div></div></div></div><div class=""><div class=""></div></div></div></div></div></div></div></div></pre>

---

# 11. BILLING DATABASE

## invoices

<pre class="overflow-visible! px-0!" data-start="7593" data-end="7868"><div class="relative w-full mt-4 mb-1"><div class=""><div class="contents"><div class="border border-token-border-light border-radius-3xl corner-superellipse/1.1 rounded-3xl"><div class="relative h-full w-full border-radius-3xl bg-token-bg-elevated-secondary corner-superellipse/1.1 overflow-clip rounded-3xl lxnfua_clipPathFallback"><div class="pointer-events-none absolute inset-x-4 top-12 bottom-4"><div class="pointer-events-none sticky z-40 shrink-0 z-1!"><div class="sticky bg-token-border-light"></div></div></div><div class="relative"><div class="h-full min-h-0 min-w-0"><div class="h-full min-h-0 min-w-0"><div class=""><div class="relative"><div class=""><div class="relative z-0 flex max-w-full"><div id="code-block-viewer" dir="ltr" class="q9tKkq_viewer cm-editor z-10 light:cm-light dark:cm-light flex h-full w-full flex-col items-stretch ͼs ͼ16"><div class="cm-scroller"><pre class="cm-content q9tKkq_readonly m-0"><code><span class="ͼv">CREATE</span><span></span><span class="ͼv">TABLE</span><span> invoices (</span><br/><br/><span>    id BIGSERIAL </span><span class="ͼv">PRIMARY</span><span></span><span class="ͼv">KEY</span><span>,</span><br/><br/><span>    invoice_no </span><span class="ͼ11">VARCHAR</span><span>(</span><span class="ͼy">50</span><span>),</span><br/><br/><span>    patient_id BIGINT,</span><br/><br/><span>    encounter_id BIGINT,</span><br/><br/><span>    total_amount </span><span class="ͼ11">NUMERIC</span><span>(</span><span class="ͼy">18</span><span>,</span><span class="ͼy">2</span><span>),</span><br/><br/><span>    discount_amount </span><span class="ͼ11">NUMERIC</span><span>(</span><span class="ͼy">18</span><span>,</span><span class="ͼy">2</span><span>),</span><br/><br/><span>    payable_amount </span><span class="ͼ11">NUMERIC</span><span>(</span><span class="ͼy">18</span><span>,</span><span class="ͼy">2</span><span>),</span><br/><br/><span>    status </span><span class="ͼ11">VARCHAR</span><span>(</span><span class="ͼy">50</span><span>)</span><br/><span>);</span></code></pre></div></div></div></div></div></div></div></div><div class=""><div class=""></div></div></div></div></div></div></div></div></pre>

---

## invoice_items

<pre class="overflow-visible! px-0!" data-start="7893" data-end="8133"><div class="relative w-full mt-4 mb-1"><div class=""><div class="contents"><div class="border border-token-border-light border-radius-3xl corner-superellipse/1.1 rounded-3xl"><div class="relative h-full w-full border-radius-3xl bg-token-bg-elevated-secondary corner-superellipse/1.1 overflow-clip rounded-3xl lxnfua_clipPathFallback"><div class="pointer-events-none absolute inset-x-4 top-12 bottom-4"><div class="pointer-events-none sticky z-40 shrink-0 z-1!"><div class="sticky bg-token-border-light"></div></div></div><div class="relative"><div class="h-full min-h-0 min-w-0"><div class="h-full min-h-0 min-w-0"><div class=""><div class="relative"><div class=""><div class="relative z-0 flex max-w-full"><div id="code-block-viewer" dir="ltr" class="q9tKkq_viewer cm-editor z-10 light:cm-light dark:cm-light flex h-full w-full flex-col items-stretch ͼs ͼ16"><div class="cm-scroller"><pre class="cm-content q9tKkq_readonly m-0"><code><span class="ͼv">CREATE</span><span></span><span class="ͼv">TABLE</span><span> invoice_items (</span><br/><br/><span>    id BIGSERIAL </span><span class="ͼv">PRIMARY</span><span></span><span class="ͼv">KEY</span><span>,</span><br/><br/><span>    invoice_id BIGINT,</span><br/><br/><span>    service_code </span><span class="ͼ11">VARCHAR</span><span>(</span><span class="ͼy">50</span><span>),</span><br/><br/><span>    service_name </span><span class="ͼ11">VARCHAR</span><span>(</span><span class="ͼy">255</span><span>),</span><br/><br/><span>    quantity </span><span class="ͼ11">INTEGER</span><span>,</span><br/><br/><span>    unit_price </span><span class="ͼ11">NUMERIC</span><span>(</span><span class="ͼy">18</span><span>,</span><span class="ͼy">2</span><span>),</span><br/><br/><span>    amount </span><span class="ͼ11">NUMERIC</span><span>(</span><span class="ͼy">18</span><span>,</span><span class="ͼy">2</span><span>)</span><br/><span>);</span></code></pre></div></div></div></div></div></div></div></div><div class=""><div class=""></div></div></div></div></div></div></div></div></pre>

---

## payments

<pre class="overflow-visible! px-0!" data-start="8153" data-end="8328"><div class="relative w-full mt-4 mb-1"><div class=""><div class="contents"><div class="border border-token-border-light border-radius-3xl corner-superellipse/1.1 rounded-3xl"><div class="relative h-full w-full border-radius-3xl bg-token-bg-elevated-secondary corner-superellipse/1.1 overflow-clip rounded-3xl lxnfua_clipPathFallback"><div class="pointer-events-none absolute inset-x-4 top-12 bottom-4"><div class="pointer-events-none sticky z-40 shrink-0 z-1!"><div class="sticky bg-token-border-light"></div></div></div><div class="relative"><div class="h-full min-h-0 min-w-0"><div class="h-full min-h-0 min-w-0"><div class=""><div class="relative"><div class=""><div class="relative z-0 flex max-w-full"><div id="code-block-viewer" dir="ltr" class="q9tKkq_viewer cm-editor z-10 light:cm-light dark:cm-light flex h-full w-full flex-col items-stretch ͼs ͼ16"><div class="cm-scroller"><pre class="cm-content q9tKkq_readonly m-0"><code><span class="ͼv">CREATE</span><span></span><span class="ͼv">TABLE</span><span> payments (</span><br/><br/><span>    id BIGSERIAL </span><span class="ͼv">PRIMARY</span><span></span><span class="ͼv">KEY</span><span>,</span><br/><br/><span>    invoice_id BIGINT,</span><br/><br/><span>    payment_method </span><span class="ͼ11">VARCHAR</span><span>(</span><span class="ͼy">50</span><span>),</span><br/><br/><span>    amount </span><span class="ͼ11">NUMERIC</span><span>(</span><span class="ͼy">18</span><span>,</span><span class="ͼy">2</span><span>),</span><br/><br/><span>    paid_at </span><span class="ͼ11">TIMESTAMP</span><br/><span>);</span></code></pre></div></div></div></div></div></div></div></div><div class=""><div class=""></div></div></div></div></div></div></div></div></pre>

---

# 12. PHARMACY DATABASE

Database: `his_pharmacy_db`

## medicines

```sql
CREATE TABLE medicines (
    id BIGSERIAL PRIMARY KEY,
    medicine_code VARCHAR(50) UNIQUE NOT NULL,
    medicine_name VARCHAR(255) NOT NULL,
    generic_name VARCHAR(255),
    unit VARCHAR(50) NOT NULL,
    unit_price NUMERIC(18, 2) NOT NULL,
    cost_price NUMERIC(18, 2),
    active BOOLEAN DEFAULT TRUE NOT NULL,
    created_at TIMESTAMP,
    updated_at TIMESTAMP,
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    version BIGINT DEFAULT 0 NOT NULL
);
```

---

## inventory_batches

```sql
CREATE TABLE inventory_batches (
    id BIGSERIAL PRIMARY KEY,
    medicine_id BIGINT NOT NULL REFERENCES medicines(id),
    batch_no VARCHAR(100) NOT NULL,
    quantity INTEGER NOT NULL,
    remaining_quantity INTEGER NOT NULL,
    unit_cost NUMERIC(18, 2),
    manufacture_date DATE,
    expiry_date DATE NOT NULL,
    received_date DATE NOT NULL,
    supplier VARCHAR(255),
    invoice_no VARCHAR(100),
    active BOOLEAN DEFAULT TRUE NOT NULL,
    created_at TIMESTAMP,
    updated_at TIMESTAMP,
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    version BIGINT DEFAULT 0 NOT NULL
);
```

---

## dispense_records

```sql
CREATE TABLE dispense_records (
    id BIGSERIAL PRIMARY KEY,
    prescription_id BIGINT NOT NULL,
    pharmacist_id BIGINT NOT NULL,
    dispense_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    notes TEXT,
    created_at TIMESTAMP,
    updated_at TIMESTAMP,
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    version BIGINT DEFAULT 0 NOT NULL
);
```

---

## dispense_items

```sql
CREATE TABLE dispense_items (
    id BIGSERIAL PRIMARY KEY,
    dispense_record_id BIGINT NOT NULL REFERENCES dispense_records(id) ON DELETE CASCADE,
    prescription_item_id BIGINT NOT NULL,
    medicine_id BIGINT NOT NULL REFERENCES medicines(id),
    batch_id BIGINT NOT NULL REFERENCES inventory_batches(id),
    quantity_dispensed INTEGER NOT NULL,
    unit_price_at_dispense NUMERIC(18, 2) NOT NULL,
    created_at TIMESTAMP,
    updated_at TIMESTAMP,
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    version BIGINT DEFAULT 0 NOT NULL
);
```

---

## inventory_transactions

```sql
CREATE TABLE inventory_transactions (
    id BIGSERIAL PRIMARY KEY,
    medicine_id BIGINT NOT NULL REFERENCES medicines(id),
    batch_id BIGINT REFERENCES inventory_batches(id),
    transaction_type VARCHAR(30) NOT NULL,
    quantity_change INTEGER NOT NULL,
    reference_id BIGINT,
    reference_type VARCHAR(50),
    transaction_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    performed_by VARCHAR(100),
    notes TEXT,
    created_at TIMESTAMP,
    updated_at TIMESTAMP,
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    version BIGINT DEFAULT 0 NOT NULL
);
```

---

# 13. PHASE IMPLEMENTATION STATUS

Trạng thái hiện tại của NovaCare HIS:

```text
IDENTITY              ✅ Hoàn thành
PATIENT               ✅ Hoàn thành
GATEWAY               ✅ Hoàn thành
RABBITMQ              ✅ Hoàn thành
RBAC                  ✅ Hoàn thành
MASTER DATA SERVICE   ✅ Hoàn thành
STAFF DIRECTORY       ✅ Hoàn thành
DOCTOR SCHEDULE       ✅ Hoàn thành
APPOINTMENT SERVICE   ✅ Hoàn thành
QUEUE SERVICE         ✅ Hoàn thành
EMR SERVICE           ✅ Hoàn thành
PRESCRIPTION SERVICE  ✅ Hoàn thành
PHARMACY SERVICE      ✅ Hoàn thành (Phase 4A)
```

---

# 14. MODULE TRIỂN KHAI TIẾP THEO

Các phân hệ tiếp theo cần triển khai để hoàn thiện Phase 4 & Phase 5:
1. **Billing Service** – tính tiền khám, viện phí ngoại trú & đồng chi trả BHYT.
2. **Notification Service** – gửi email, tin nhắn thông báo cho bệnh nhân qua hàng đợi sự kiện.
3. **LIS (Laboratory Service)** – liên thông kết quả xét nghiệm.
4. **RIS (Radiology Service)** – liên thông kết quả siêu âm, chụp chiếu chẩn đoán hình ảnh.
