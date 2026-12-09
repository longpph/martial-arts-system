(function () {
  "use strict";

  var UI_MESSAGES = {
    vi: {
      selectPrivateArt: "-- Chọn bộ môn HLV nhận kèm 1-1 --",
      selectCoachFirst: "-- Vui lòng chọn HLV trước --",
      selectCoachAndDate: "Chọn Huấn luyện viên và Ngày tập để xem khung giờ trống thực tế.",
      loadingSlots: "Đang tải khung giờ rảnh thực tế...",
      noSlotsAvailable: "HLV không có khung giờ rảnh trống vào ngày này.",
      loadSlotsError: "Không thể tải khung giờ tự động. Bạn vẫn có thể nhập trực tiếp giờ tập bên dưới.",
      minuteShort: "p",
      uploading: "Đang tải...",
      lightboxAria: "Xem ảnh phóng lớn",
      lightboxClose: "Đóng xem ảnh",
      lightboxPrev: "Ảnh trước",
      lightboxNext: "Ảnh kế tiếp",
      lightboxAlt: "Hình ảnh phóng lớn",
      paginationNavAria: "Phân trang danh sách",
      paginationPrev: "Trước",
      paginationNext: "Sau",
      paginationPrevAria: "Trang trước",
      paginationNextAria: "Trang sau",
      paginationPageAria: "Trang ",
      paginationInfo: "Hiển thị {start}–{end} / {total} bản ghi",
      searchPlaceholder: "Tìm theo tên, mã, thông tin...",
      searchAria: "Tìm kiếm trong danh sách",
      searchClearAria: "Xóa từ khóa tìm kiếm",
      searchMatchCount: "Tìm thấy {matched} / {total} bản ghi",
      searchEmpty: "Không tìm thấy bản ghi nào khớp với từ khóa.",
      calPrevWeek: "Tuần trước",
      calNextWeek: "Tuần sau",
      calPrevMonth: "Tháng trước",
      calNextMonth: "Tháng sau",
      calToday: "Hôm nay",
      calViewWeek: "Theo tuần",
      calViewMonth: "Theo tháng",
      calJumpDateAria: "Chuyển nhanh đến ngày",
      calTimeCol: "Khung giờ",
      calWeekLabel: "Tuần",
      calMonthLabel: "Tháng",
      calSessionsInWeek: "{count} buổi trong tuần",
      calSessionsInMonth: "{count} buổi trong tháng",
      calEmptyPeriod: "Không có buổi tập nào trong khoảng thời gian này.",
      calSwitchToWeekTitle: "Xem lịch tuần của ngày này",
      calDaysFull: ["Thứ 2", "Thứ 3", "Thứ 4", "Thứ 5", "Thứ 6", "Thứ 7", "Chủ Nhật"],
      calDaysShort: ["T2", "T3", "T4", "T5", "T6", "T7", "CN"],
      calBands: [
        { key: "morning", label: "Sáng", hint: "06:00 – 11:59" },
        { key: "afternoon", label: "Chiều", hint: "12:00 – 16:59" },
        { key: "evening1", label: "Tối · Ca 1", hint: "17:00 – 19:29" },
        { key: "evening2", label: "Tối · Ca 2", hint: "19:30 – 20:59" },
        { key: "late", label: "Tối muộn", hint: "21:00 – 23:59" }
      ]
    },
    en: {
      selectPrivateArt: "-- Select a discipline for 1-on-1 --",
      selectCoachFirst: "-- Please select a coach first --",
      selectCoachAndDate: "Select a Coach and Training date to view live available time slots.",
      loadingSlots: "Loading available time slots...",
      noSlotsAvailable: "This coach has no available slots on the selected date.",
      loadSlotsError: "Could not load slots automatically. You can still enter your preferred time below.",
      minuteShort: "m",
      uploading: "Uploading...",
      lightboxAria: "Enlarged image viewer",
      lightboxClose: "Close image viewer",
      lightboxPrev: "Previous image",
      lightboxNext: "Next image",
      lightboxAlt: "Enlarged image",
      paginationNavAria: "List pagination",
      paginationPrev: "Prev",
      paginationNext: "Next",
      paginationPrevAria: "Previous page",
      paginationNextAria: "Next page",
      paginationPageAria: "Page ",
      paginationInfo: "Showing {start}–{end} of {total} items",
      searchPlaceholder: "Search by name, code, details...",
      searchAria: "Search this list",
      searchClearAria: "Clear search",
      searchMatchCount: "Found {matched} of {total} items",
      searchEmpty: "No matching records found.",
      calPrevWeek: "Prev week",
      calNextWeek: "Next week",
      calPrevMonth: "Prev month",
      calNextMonth: "Next month",
      calToday: "Today",
      calViewWeek: "Week",
      calViewMonth: "Month",
      calJumpDateAria: "Jump to date",
      calTimeCol: "Time slot",
      calWeekLabel: "Week",
      calMonthLabel: "Month",
      calSessionsInWeek: "{count} sessions this week",
      calSessionsInMonth: "{count} sessions this month",
      calEmptyPeriod: "No sessions scheduled in this period.",
      calSwitchToWeekTitle: "View this date in week view",
      calDaysFull: ["Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday"],
      calDaysShort: ["Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"],
      calBands: [
        { key: "morning", label: "Morning", hint: "06:00 – 11:59" },
        { key: "afternoon", label: "Afternoon", hint: "12:00 – 16:59" },
        { key: "evening1", label: "Evening · Slot 1", hint: "17:00 – 19:29" },
        { key: "evening2", label: "Evening · Slot 2", hint: "19:30 – 20:59" },
        { key: "late", label: "Late Evening", hint: "21:00 – 23:59" }
      ]
    }
  };

  function uiText(key) {
    var lang = (document.documentElement.lang || "vi").toLowerCase().indexOf("en") === 0 ? "en" : "vi";
    return (UI_MESSAGES[lang] && UI_MESSAGES[lang][key]) || UI_MESSAGES.vi[key] || "";
  }

  document.addEventListener("DOMContentLoaded", function () {
    initPublicNavbarToggle();
    initActiveNavbarLinks();
    initUserMenuDropdowns();
    initDashboardSidebarToggle();
    initDismissibleAlerts();
    initConfirmForms(document);
    initPreventDoubleSubmit(document);
    initRoleDependentSections();
    initAvailabilityTypeToggle();
    initPrivateBookingSlots();
    initMartialArtTiltStage();
    initMartialArtTurntables();
    initAutoFilterForms();
    initAutoSubmitFileInputs();
    initHorizontalCarousels(document);
    initImageLightbox();
    initAdminClassForm();
    initPromotionDecisionForms(document);
    initRefundMethodForms(document);
    initPagination(document);
    initScheduleCalendars(document);
    initBeltRankDragReorder(document);
  });

  window.addEventListener("pageshow", function (evt) {
    if (!evt.persisted) {
      return;
    }
    document.querySelectorAll('form[data-prevent-double-submit] button[type="submit"]').forEach(function (btn) {
      btn.disabled = false;
      var originalText = btn.getAttribute("data-original-text");
      if (originalText) {
        btn.textContent = originalText;
      }
    });
  });

  function initPublicNavbarToggle() {
    var toggle = document.querySelector("[data-navbar-toggle]");
    var navbar = document.querySelector("[data-navbar]");
    if (!toggle || !navbar) {
      return;
    }
    toggle.addEventListener("click", function () {
      var isOpen = navbar.classList.toggle("is-open");
      toggle.setAttribute("aria-expanded", String(isOpen));
    });
    document.addEventListener("keydown", function (evt) {
      if (evt.key === "Escape" && navbar.classList.contains("is-open")) {
        navbar.classList.remove("is-open");
        toggle.setAttribute("aria-expanded", "false");
        toggle.focus();
      }
    });
  }

  function initActiveNavbarLinks() {
    var currentPath = window.location.pathname || "/";
    document.querySelectorAll(".navbar__links .navbar__link").forEach(function (link) {
      var href = link.getAttribute("href");
      if (!href) {
        return;
      }
      var linkPath = new URL(href, window.location.origin).pathname;
      var isHome = linkPath === "/" || linkPath === "";
      var isActive = isHome
        ? (currentPath === "/" || currentPath === "")
        : (currentPath === linkPath || currentPath.indexOf(linkPath + "/") === 0);
      if (isActive) {
        link.classList.add("navbar__link--active");
        link.setAttribute("aria-current", "page");
      }
    });
  }

  function initUserMenuDropdowns() {
    var menus = document.querySelectorAll("details[data-user-menu]");
    if (!menus.length) {
      return;
    }

    menus.forEach(function (menu) {
      menu.addEventListener("toggle", function () {
        if (!menu.open) {
          return;
        }
        menus.forEach(function (other) {
          if (other !== menu && other.open) {
            other.removeAttribute("open");
          }
        });
      });
    });

    document.addEventListener("click", function (evt) {
      menus.forEach(function (menu) {
        if (menu.open && !menu.contains(evt.target)) {
          menu.removeAttribute("open");
        }
      });
    });

    document.addEventListener("keydown", function (evt) {
      if (evt.key !== "Escape") {
        return;
      }
      menus.forEach(function (menu) {
        if (menu.open) {
          var trigger = menu.querySelector("[data-user-menu-trigger]");
          menu.removeAttribute("open");
          if (trigger) {
            trigger.focus();
          }
        }
      });
    });
  }

  function initDashboardSidebarToggle() {
    var toggle = document.querySelector("[data-sidebar-toggle]");
    var sidebar = document.querySelector("[data-sidebar]");
    var backdrop = document.querySelector("[data-sidebar-backdrop]");
    if (!toggle || !sidebar || !backdrop) {
      return;
    }

    function setOpen(open) {
      sidebar.classList.toggle("is-open", open);
      backdrop.classList.toggle("is-open", open);
      toggle.setAttribute("aria-expanded", String(open));
    }

    toggle.addEventListener("click", function () {
      setOpen(!sidebar.classList.contains("is-open"));
    });

    backdrop.addEventListener("click", function () {
      setOpen(false);
    });

    document.addEventListener("keydown", function (evt) {
      if (evt.key === "Escape" && sidebar.classList.contains("is-open")) {
        setOpen(false);
        toggle.focus();
      }
    });
  }

  function initDismissibleAlerts() {
    document.querySelectorAll("[data-alert-close]").forEach(function (btn) {
      btn.addEventListener("click", function () {
        var alert = btn.closest(".alert");
        if (alert) {
          alert.remove();
        }
      });
    });
  }

  function initConfirmForms(root) {
    var scope = root || document;
    scope.querySelectorAll("form[data-confirm]").forEach(function (form) {
      if (form.getAttribute("data-confirm-bound") === "true") {
        return;
      }
      form.setAttribute("data-confirm-bound", "true");
      form.addEventListener("submit", function (evt) {
        var message = form.getAttribute("data-confirm");
        if (message && !window.confirm(message)) {
          evt.preventDefault();
        }
      });
    });
  }

  function initPreventDoubleSubmit(root) {
    var scope = root || document;
    scope.querySelectorAll("form[data-prevent-double-submit]").forEach(function (form) {
      if (form.getAttribute("data-double-submit-bound") === "true") {
        return;
      }
      form.setAttribute("data-double-submit-bound", "true");
      form.addEventListener("submit", function (evt) {
        if (evt.defaultPrevented) {
          return;
        }
        var submitBtn = form.querySelector('button[type="submit"]');
        if (submitBtn && !submitBtn.disabled) {
          if (!submitBtn.getAttribute("data-original-text")) {
            submitBtn.setAttribute("data-original-text", submitBtn.textContent);
          }
          submitBtn.disabled = true;
          var loadingText = submitBtn.getAttribute("data-loading-text");
          if (loadingText) {
            submitBtn.textContent = loadingText;
          }
        }
      });
    });
  }

  function initPromotionDecisionForms(root) {
    var scope = root || document;
    scope.querySelectorAll("form[data-promotion-decision-form]").forEach(function (form) {
      var select = form.querySelector("[data-promotion-decision-select]");
      var noteInput = form.querySelector("[data-promotion-note-input]");
      var submitBtn = form.querySelector("[data-promotion-submit]");
      if (!select || !noteInput || !submitBtn) {
        return;
      }

      function syncDecision() {
        var isReject = select.value === "reject";
        var nextAction = isReject
          ? form.getAttribute("data-reject-action")
          : form.getAttribute("data-approve-action");
        if (nextAction) {
          form.setAttribute("action", nextAction);
        }

        var nextPlaceholder = isReject
          ? noteInput.getAttribute("data-reject-placeholder")
          : noteInput.getAttribute("data-approve-placeholder");
        if (nextPlaceholder) {
          noteInput.setAttribute("placeholder", nextPlaceholder);
          noteInput.setAttribute("aria-label", nextPlaceholder);
        }

        var nextLabel = isReject
          ? submitBtn.getAttribute("data-reject-label")
          : submitBtn.getAttribute("data-approve-label");
        if (nextLabel) {
          submitBtn.textContent = nextLabel;
          submitBtn.setAttribute("data-original-text", nextLabel);
        }

        var nextLoading = isReject
          ? submitBtn.getAttribute("data-reject-loading")
          : submitBtn.getAttribute("data-approve-loading");
        if (nextLoading) {
          submitBtn.setAttribute("data-loading-text", nextLoading);
        }

        if (noteInput.hasAttribute("data-reject-required")) {
          noteInput.required = isReject;
        }

        submitBtn.classList.toggle("btn--primary", !isReject);
        submitBtn.classList.toggle("btn--danger-ghost", isReject);
      }

      select.addEventListener("change", syncDecision);
      syncDecision();
    });
  }

  function initRefundMethodForms(root) {
    var scope = root || document;
    scope.querySelectorAll("form[data-refund-method-form]").forEach(function (form) {
      var methodSelect = form.querySelector("[data-refund-method-select]");
      var bankGroup = form.querySelector("[data-refund-bank-group]");
      var bankInput = form.querySelector("[data-refund-bank-input]");
      if (!methodSelect || !bankGroup || !bankInput) {
        return;
      }

      function syncRefundMethod() {
        var isTransfer = methodSelect.value === "BANK_TRANSFER";
        bankGroup.hidden = !isTransfer;
        bankInput.disabled = !isTransfer;
        bankInput.required = isTransfer;
      }

      methodSelect.addEventListener("change", syncRefundMethod);
      syncRefundMethod();
    });
  }

  function initRoleDependentSections() {
    document.querySelectorAll("form[data-role-form]").forEach(function (form) {
      var checkboxes = form.querySelectorAll('input[type="checkbox"][name="roleCodes"]');
      var sections = form.querySelectorAll("[data-role-section]");
      if (!checkboxes.length || !sections.length) {
        return;
      }

      function syncVisibility() {
        var activeRoles = {};
        checkboxes.forEach(function (cb) {
          if (cb.checked) {
            activeRoles[cb.value] = true;
          }
        });

        sections.forEach(function (section) {
          var requiredRole = section.getAttribute("data-role-section");
          var visible = Boolean(activeRoles[requiredRole]);
          section.hidden = !visible;
          section.querySelectorAll("input, select, textarea").forEach(function (field) {
            field.disabled = !visible;
          });
        });
      }

      checkboxes.forEach(function (cb) {
        cb.addEventListener("change", syncVisibility);
      });
      syncVisibility();
    });
  }

  function initAvailabilityTypeToggle() {
    document.querySelectorAll("form[data-availability-form]").forEach(function (form) {
      var typeSelect = form.querySelector("[data-availability-type]");
      var recurringGroup = form.querySelector("[data-availability-recurring-group]");
      var dateGroup = form.querySelector("[data-availability-date-group]");
      if (!typeSelect || !recurringGroup || !dateGroup) {
        return;
      }

      function syncMode() {
        var isRecurring = typeSelect.value === "true";
        recurringGroup.hidden = !isRecurring;
        dateGroup.hidden = isRecurring;
        recurringGroup.querySelectorAll("select, input").forEach(function (el) {
          el.disabled = !isRecurring;
        });
        dateGroup.querySelectorAll("select, input").forEach(function (el) {
          el.disabled = isRecurring;
          el.required = !isRecurring;
        });
      }

      typeSelect.addEventListener("change", syncMode);
      syncMode();
    });
  }

  function initPrivateBookingSlots() {
    document.querySelectorAll("form[data-private-booking-form]").forEach(function (form) {
      var instructorSelect = form.querySelector("[data-booking-instructor]");
      var artSelect = form.querySelector("[data-booking-martial-art]");
      var dateInput = form.querySelector("[data-booking-date]");
      var startInput = form.querySelector("[data-booking-start]");
      var endInput = form.querySelector("[data-booking-end]");
      var slotsBox = form.querySelector("[data-available-slots-container]");
      if (!instructorSelect || !artSelect || !dateInput || !slotsBox) {
        return;
      }

      function syncSpecialties() {
        var selectedOption = instructorSelect.options[instructorSelect.selectedIndex];
        var rawSpec = selectedOption ? selectedOption.getAttribute("data-specialties") : "";
        var currentVal = artSelect.value;

        artSelect.innerHTML = "";
        var placeholder = document.createElement("option");
        placeholder.value = "";
        placeholder.textContent = rawSpec ? uiText("selectPrivateArt") : uiText("selectCoachFirst");
        artSelect.appendChild(placeholder);

        if (rawSpec) {
          rawSpec.split("|").forEach(function (pair) {
            var parts = pair.split(":");
            if (parts.length >= 2) {
              var opt = document.createElement("option");
              opt.value = parts[0];
              opt.textContent = parts.slice(1).join(":");
              if (parts[0] === currentVal) {
                opt.selected = true;
              }
              artSelect.appendChild(opt);
            }
          });
          if (artSelect.options.length === 2 && !artSelect.value) {
            artSelect.selectedIndex = 1;
          }
        }
      }

      function addOneHourCapped(startStr, maxEndStr) {
        var sp = startStr.split(":").map(Number);
        var ep = maxEndStr.split(":").map(Number);
        var startMin = sp[0] * 60 + sp[1];
        var maxEndMin = ep[0] * 60 + ep[1];
        var targetEnd = Math.min(startMin + 60, maxEndMin);
        var hh = String(Math.floor(targetEnd / 60)).padStart(2, "0");
        var mm = String(targetEnd % 60).padStart(2, "0");
        return hh + ":" + mm;
      }

      var slotsController = null;

      function loadSlots() {
        var instructorId = instructorSelect.value;
        var dateVal = dateInput.value;
        if (slotsController) {
          slotsController.abort();
          slotsController = null;
        }
        if (!instructorId || !dateVal) {
          slotsBox.innerHTML = '<span class="text-xs text-muted">' + uiText("selectCoachAndDate") + '</span>';
          return;
        }

        var reqController = typeof window.AbortController === "function" ? new AbortController() : null;
        slotsController = reqController;
        slotsBox.innerHTML = '<span class="text-xs text-muted">' + uiText("loadingSlots") + '</span>';
        fetch("/api/v1/instructors/" + encodeURIComponent(instructorId) + "/available-slots?date=" + encodeURIComponent(dateVal), {
          headers: { "Accept": "application/json" },
          signal: reqController ? reqController.signal : undefined
        })
          .then(function (resp) {
            if (!resp.ok) {
              throw new Error("HTTP " + resp.status);
            }
            return resp.json();
          })
          .then(function (slots) {
            if (slotsController !== reqController) {
              return;
            }
            if (!Array.isArray(slots) || slots.length === 0) {
              slotsBox.innerHTML = '<span class="text-xs text-muted">' + uiText("noSlotsAvailable") + '</span>';
              return;
            }
            var list = document.createElement("div");
            list.className = "slot-pill-list";
            slots.forEach(function (slot) {
              var btn = document.createElement("button");
              btn.type = "button";
              btn.className = "slot-pill tabular-nums";
              btn.textContent = slot.timeRangeLabel + " (" + slot.durationMinutes + uiText("minuteShort") + ")";
              btn.addEventListener("click", function () {
                list.querySelectorAll(".slot-pill").forEach(function (b) {
                  b.classList.remove("is-selected");
                });
                btn.classList.add("is-selected");
                var startShort = String(slot.startTime).substring(0, 5);
                var endShort = String(slot.endTime).substring(0, 5);
                if (startInput) {
                  startInput.value = startShort;
                }
                if (endInput) {
                  endInput.value = addOneHourCapped(startShort, endShort);
                }
              });
              list.appendChild(btn);
            });
            slotsBox.innerHTML = "";
            slotsBox.appendChild(list);
          })
          .catch(function (err) {
            if (err && err.name === "AbortError") {
              return;
            }
            slotsBox.innerHTML = '<span class="text-xs text-muted">' + uiText("loadSlotsError") + '</span>';
          });
      }

      instructorSelect.addEventListener("change", function () {
        syncSpecialties();
        loadSlots();
      });
      dateInput.addEventListener("change", loadSlots);

      syncSpecialties();
      if (instructorSelect.value && dateInput.value) {
        loadSlots();
      }
    });
  }

  function initMartialArtTiltStage() {
    if (window.matchMedia && window.matchMedia("(prefers-reduced-motion: reduce)").matches) {
      return;
    }
    document.querySelectorAll("[data-tilt-stage]").forEach(function (stage) {
      var img = stage.querySelector(".art-card__cutout");
      if (!img) {
        return;
      }
      stage.addEventListener("pointermove", function (evt) {
        var rect = stage.getBoundingClientRect();
        var relX = (evt.clientX - rect.left) / rect.width - 0.5;
        var relY = (evt.clientY - rect.top) / rect.height - 0.5;
        var rotateY = relX * 22;
        var rotateX = -relY * 14;
        img.style.transform = "rotateX(" + rotateX.toFixed(1) + "deg) rotateY(" + rotateY.toFixed(1) + "deg) scale(1.04)";
      });
      stage.addEventListener("pointerleave", function () {
        img.style.transform = "";
      });
    });
  }

  function initMartialArtTurntables() {
    var prefersReduced = window.matchMedia && window.matchMedia("(prefers-reduced-motion: reduce)").matches;
    if (!prefersReduced) {
      return;
    }
    document.querySelectorAll(".art-card__model[auto-rotate]").forEach(function (viewer) {
      viewer.removeAttribute("auto-rotate");
    });
  }

  function initAutoFilterForms() {
    document.querySelectorAll("form[data-auto-filter-form]").forEach(function (form) {
      var cardScope = form.closest(".card");
      var target = (cardScope && cardScope.querySelector("[data-auto-filter-target]"))
        || document.querySelector("[data-auto-filter-target]");
      var activeController = null;
      var debounceTimer = null;

      function buildFilterUrl() {
        var url = new URL(form.getAttribute("action") || window.location.pathname, window.location.origin);
        var params = new URLSearchParams();
        new FormData(form).forEach(function (value, key) {
          var str = String(value).trim();
          if (str !== "") {
            params.append(key, str);
          }
        });
        url.search = params.toString();
        return url;
      }

      function applyFilter() {
        var nextUrl = buildFilterUrl();
        if (!target || typeof window.fetch !== "function" || typeof window.DOMParser !== "function") {
          window.location.assign(nextUrl.toString());
          return;
        }

        if (activeController) {
          activeController.abort();
        }
        var reqController = typeof window.AbortController === "function" ? new AbortController() : null;
        activeController = reqController;
        target.setAttribute("aria-busy", "true");

        fetch(nextUrl.toString(), {
          headers: { "X-Requested-With": "XMLHttpRequest" },
          signal: reqController ? reqController.signal : undefined
        })
          .then(function (resp) {
            if (!resp.ok) {
              throw new Error("HTTP " + resp.status);
            }
            return resp.text();
          })
          .then(function (html) {
            if (activeController !== reqController) {
              return;
            }
            var doc = new DOMParser().parseFromString(html, "text/html");
            var targetKey = target.getAttribute("data-auto-filter-target");
            var targetSelector = targetKey
              ? '[data-auto-filter-target="' + targetKey + '"]'
              : "[data-auto-filter-target]";
            var freshTarget = doc.querySelector(targetSelector);
            if (!freshTarget) {
              window.location.assign(nextUrl.toString());
              return;
            }
            cleanupCarousels(target);
            target.innerHTML = freshTarget.innerHTML;

            document.querySelectorAll("[data-auto-filter-sync]").forEach(function (el) {
              var key = el.getAttribute("data-auto-filter-sync");
              var freshEl = doc.querySelector('[data-auto-filter-sync="' + key + '"]');
              if (freshEl) {
                el.innerHTML = freshEl.innerHTML;
              }
            });

            // Đồng bộ hidden inputs của các form bộ lọc hoặc form thao tác khác trên cùng trang
            var urlParams = new URLSearchParams(nextUrl.search);
            document.querySelectorAll('form input[type="hidden"]').forEach(function (hiddenInput) {
              var fieldName = hiddenInput.getAttribute("name");
              if (!fieldName || fieldName === "_csrf") {
                return;
              }
              if (form.contains(hiddenInput)) {
                return;
              }
              var sourceField = form.querySelector('[name="' + fieldName + '"]');
              if (sourceField) {
                hiddenInput.value = urlParams.get(fieldName) || "";
              }
            });

            initConfirmForms(target);
            initPreventDoubleSubmit(target);
            initPromotionDecisionForms(target);
            initRefundMethodForms(target);
            initHorizontalCarousels(target);
            initPagination(target);
            initBeltRankDragReorder(target);
            var carousel = target.querySelector("[data-carousel]");
            if (carousel) {
              scrollElementToViewportCenter(carousel);
            }
            if (window.history && typeof window.history.replaceState === "function") {
              window.history.replaceState(null, "", nextUrl.pathname + nextUrl.search);
            }
          })
          .catch(function (err) {
            if (err && err.name === "AbortError") {
              return;
            }
            window.location.assign(nextUrl.toString());
          })
          .finally(function () {
            if (activeController === reqController) {
              target.removeAttribute("aria-busy");
            }
          });
      }

      form.addEventListener("submit", function (evt) {
        evt.preventDefault();
        if (debounceTimer) {
          window.clearTimeout(debounceTimer);
          debounceTimer = null;
        }
        applyFilter();
      });

      form.querySelectorAll("select, input[type='checkbox'], input[type='radio'], input[type='date']").forEach(function (field) {
        field.addEventListener("change", applyFilter);
      });

      form.querySelectorAll("input[type='search'], input[type='text']").forEach(function (field) {
        field.addEventListener("input", function () {
          if (debounceTimer) {
            window.clearTimeout(debounceTimer);
          }
          debounceTimer = window.setTimeout(applyFilter, 260);
        });
      });
    });
  }

  function initAutoSubmitFileInputs() {
    document.querySelectorAll("[data-file-trigger]").forEach(function (trigger) {
      var inputId = trigger.getAttribute("data-file-trigger");
      var fileInput = inputId ? document.getElementById(inputId) : null;
      if (!fileInput) {
        return;
      }
      trigger.addEventListener("click", function () {
        fileInput.click();
      });
    });

    document.querySelectorAll("input[type='file'][data-auto-submit-file]").forEach(function (input) {
      input.addEventListener("change", function () {
        if (!input.files || input.files.length === 0) {
          return;
        }
        var form = input.closest("form");
        if (form) {
          var trigger = form.querySelector("[data-file-trigger], [data-file-trigger-label]");
          if (trigger) {
            trigger.disabled = true;
            trigger.textContent = uiText("uploading");
          }
          form.submit();
        }
      });
    });
  }

  function cleanupCarousels(root) {
    var scope = root || document;
    scope.querySelectorAll("[data-carousel]").forEach(function (carousel) {
      if (typeof carousel._carouselCleanup === "function") {
        carousel._carouselCleanup();
        carousel._carouselCleanup = null;
      }
    });
  }

  function initHorizontalCarousels(root) {
    var scope = root || document;
    var prefersReduced = window.matchMedia && window.matchMedia("(prefers-reduced-motion: reduce)").matches;

    scope.querySelectorAll("[data-carousel]").forEach(function (carousel) {
      var track = carousel.querySelector("[data-carousel-track]");
      var prevBtn = carousel.querySelector("[data-carousel-prev]");
      var nextBtn = carousel.querySelector("[data-carousel-next]");
      if (!track || !prevBtn || !nextBtn) {
        return;
      }

      var cards = Array.prototype.slice.call(track.children);
      if (!cards.length) {
        return;
      }

      var activeIndex = 0;
      var rafId = null;

      function applyActiveState(index) {
        activeIndex = Math.max(0, Math.min(cards.length - 1, index));
        cards.forEach(function (card, idx) {
          var isCenter = idx === activeIndex;
          card.classList.toggle("is-active", isCenter);
          if (isCenter) {
            card.setAttribute("aria-current", "true");
          } else {
            card.removeAttribute("aria-current");
          }
        });
        prevBtn.disabled = activeIndex <= 0;
        nextBtn.disabled = activeIndex >= cards.length - 1;
      }

      function findClosestCenterIndex() {
        var trackRect = track.getBoundingClientRect();
        var viewportCenter = trackRect.left + trackRect.width / 2;
        var closestIdx = 0;
        var minDist = Infinity;

        cards.forEach(function (card, idx) {
          var rect = card.getBoundingClientRect();
          var cardCenter = rect.left + rect.width / 2;
          var dist = Math.abs(cardCenter - viewportCenter);
          if (dist < minDist) {
            minDist = dist;
            closestIdx = idx;
          }
        });
        return closestIdx;
      }

      function centerCard(index, smooth) {
        var clamped = Math.max(0, Math.min(cards.length - 1, index));
        var card = cards[clamped];
        if (!card) {
          return;
        }
        applyActiveState(clamped);
        var targetLeft = card.offsetLeft - (track.clientWidth - card.offsetWidth) / 2;
        track.scrollTo({
          left: Math.max(0, targetLeft),
          behavior: smooth && !prefersReduced ? "smooth" : "auto"
        });
      }

      function scheduleSync() {
        if (rafId !== null) {
          return;
        }
        rafId = window.requestAnimationFrame(function () {
          rafId = null;
          applyActiveState(findClosestCenterIndex());
        });
      }

      prevBtn.addEventListener("click", function () {
        centerCard(activeIndex - 1, true);
        scrollElementToViewportCenter(carousel);
      });
      nextBtn.addEventListener("click", function () {
        centerCard(activeIndex + 1, true);
        scrollElementToViewportCenter(carousel);
      });
      cards.forEach(function (card, idx) {
        card.addEventListener("click", function (evt) {
          if (idx !== activeIndex) {
            evt.preventDefault();
            centerCard(idx, true);
            scrollElementToViewportCenter(carousel);
          }
        });
      });
      track.addEventListener("keydown", function (evt) {
        if (evt.key === "ArrowLeft") {
          evt.preventDefault();
          centerCard(activeIndex - 1, true);
          scrollElementToViewportCenter(carousel);
        } else if (evt.key === "ArrowRight") {
          evt.preventDefault();
          centerCard(activeIndex + 1, true);
          scrollElementToViewportCenter(carousel);
        }
      });
      track.addEventListener("scroll", scheduleSync, { passive: true });
      var onResize = function () {
        centerCard(activeIndex, false);
      };
      window.addEventListener("resize", onResize, { passive: true });
      carousel._carouselCleanup = function () {
        window.removeEventListener("resize", onResize);
      };

      // Khi có từ 3 HLV trở lên, căn thẻ thứ 2 vào giữa ngay lúc tải để hiện rõ 2 thẻ mờ 2 bên
      var initialIndex = cards.length >= 3 ? 1 : 0;
      centerCard(initialIndex, false);
    });
  }

  function scrollElementToViewportCenter(element) {
    if (!element) {
      return;
    }
    var prefersReduced = window.matchMedia && window.matchMedia("(prefers-reduced-motion: reduce)").matches;
    var rect = element.getBoundingClientRect();
    var header = document.querySelector(".public-header");
    var headerHeight = header ? header.getBoundingClientRect().height : 0;
    var section = element.closest("section");
    var filterBar = section ? section.querySelector(".public-filter") : null;

    var blockTop = rect.top;
    var blockBottom = rect.bottom;
    if (filterBar) {
      var filterRect = filterBar.getBoundingClientRect();
      blockTop = Math.min(blockTop, filterRect.top);
    }
    var blockHeight = blockBottom - blockTop;
    var availableHeight = Math.max(0, window.innerHeight - headerHeight);
    var desiredTop = headerHeight + Math.max(12, (availableHeight - blockHeight) / 2);
    var delta = blockTop - desiredTop;
    if (Math.abs(delta) < 16) {
      return;
    }
    window.scrollTo({
      top: Math.max(0, window.scrollY + delta),
      behavior: prefersReduced ? "auto" : "smooth"
    });
  }

  function initImageLightbox() {
    var triggers = Array.prototype.slice.call(document.querySelectorAll("[data-lightbox-src]"));
    if (triggers.length === 0) {
      return;
    }

    var overlay = document.createElement("div");
    overlay.className = "lightbox";
    overlay.setAttribute("role", "dialog");
    overlay.setAttribute("aria-modal", "true");
    overlay.setAttribute("aria-label", uiText("lightboxAria"));
    overlay.hidden = true;
    overlay.innerHTML =
      '<div class="lightbox__backdrop" data-lightbox-close></div>' +
      '<div class="lightbox__stage">' +
        '<button type="button" class="lightbox__close" data-lightbox-close aria-label="' + uiText("lightboxClose") + '">' +
          '<svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">' +
            '<line x1="18" y1="6" x2="6" y2="18"></line>' +
            '<line x1="6" y1="6" x2="18" y2="18"></line>' +
          '</svg>' +
        '</button>' +
        '<button type="button" class="lightbox__nav lightbox__nav--prev" data-lightbox-prev aria-label="' + uiText("lightboxPrev") + '">' +
          '<svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">' +
            '<polyline points="15 18 9 12 15 6"></polyline>' +
          '</svg>' +
        '</button>' +
        '<figure class="lightbox__figure">' +
          '<img class="lightbox__img" src="" alt="">' +
          '<figcaption class="lightbox__footer">' +
            '<div class="lightbox__meta">' +
              '<strong class="lightbox__title"></strong>' +
              '<p class="lightbox__caption"></p>' +
            '</div>' +
            '<span class="lightbox__counter tabular-nums"></span>' +
          '</figcaption>' +
        '</figure>' +
        '<button type="button" class="lightbox__nav lightbox__nav--next" data-lightbox-next aria-label="' + uiText("lightboxNext") + '">' +
          '<svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">' +
            '<polyline points="9 18 15 12 9 6"></polyline>' +
          '</svg>' +
        '</button>' +
      '</div>';
    document.body.appendChild(overlay);

    var imgEl = overlay.querySelector(".lightbox__img");
    var titleEl = overlay.querySelector(".lightbox__title");
    var captionEl = overlay.querySelector(".lightbox__caption");
    var counterEl = overlay.querySelector(".lightbox__counter");
    var prevBtn = overlay.querySelector("[data-lightbox-prev]");
    var nextBtn = overlay.querySelector("[data-lightbox-next]");
    var closeBtn = overlay.querySelector(".lightbox__close");

    var currentItems = [];
    var currentIndex = 0;
    var lastFocused = null;

    function renderSlide() {
      var item = currentItems[currentIndex];
      if (!item) {
        return;
      }
      imgEl.src = item.src;
      imgEl.alt = item.title || uiText("lightboxAlt");
      titleEl.textContent = item.title || "";
      titleEl.hidden = !item.title;
      captionEl.textContent = item.caption || "";
      captionEl.hidden = !item.caption;

      var hasMultiple = currentItems.length > 1;
      prevBtn.hidden = !hasMultiple;
      nextBtn.hidden = !hasMultiple;
      counterEl.textContent = hasMultiple ? (currentIndex + 1) + " / " + currentItems.length : "";
      counterEl.hidden = !hasMultiple;
    }

    function openLightbox(groupName, clickedTrigger) {
      var matching = groupName
        ? triggers.filter(function (el) { return el.getAttribute("data-lightbox-group") === groupName; })
        : [clickedTrigger];

      currentItems = matching.map(function (el) {
        return {
          src: el.getAttribute("data-lightbox-src"),
          title: el.getAttribute("data-lightbox-title") || "",
          caption: el.getAttribute("data-lightbox-caption") || ""
        };
      });
      currentIndex = Math.max(0, matching.indexOf(clickedTrigger));
      lastFocused = document.activeElement;

      renderSlide();
      overlay.hidden = false;
      document.body.classList.add("is-lightbox-open");
      closeBtn.focus();
    }

    function closeLightbox() {
      if (overlay.hidden) {
        return;
      }
      overlay.hidden = true;
      document.body.classList.remove("is-lightbox-open");
      imgEl.src = "";
      if (lastFocused && typeof lastFocused.focus === "function") {
        lastFocused.focus();
      }
    }

    function stepSlide(delta) {
      if (currentItems.length <= 1) {
        return;
      }
      currentIndex = (currentIndex + delta + currentItems.length) % currentItems.length;
      renderSlide();
    }

    triggers.forEach(function (trigger) {
      trigger.addEventListener("click", function (evt) {
        evt.preventDefault();
        openLightbox(trigger.getAttribute("data-lightbox-group"), trigger);
      });
    });

    overlay.querySelectorAll("[data-lightbox-close]").forEach(function (el) {
      el.addEventListener("click", closeLightbox);
    });
    prevBtn.addEventListener("click", function () { stepSlide(-1); });
    nextBtn.addEventListener("click", function () { stepSlide(1); });

    document.addEventListener("keydown", function (evt) {
      if (overlay.hidden) {
        return;
      }
      if (evt.key === "Escape") {
        evt.preventDefault();
        closeLightbox();
      } else if (evt.key === "ArrowLeft") {
        evt.preventDefault();
        stepSlide(-1);
      } else if (evt.key === "ArrowRight") {
        evt.preventDefault();
        stepSlide(1);
      } else if (evt.key === "Tab") {
        var focusables = [closeBtn, prevBtn, nextBtn].filter(function (el) {
          return el && !el.hidden && !el.disabled;
        });
        if (!focusables.length) {
          return;
        }
        var first = focusables[0];
        var last = focusables[focusables.length - 1];
        if (evt.shiftKey && document.activeElement === first) {
          evt.preventDefault();
          last.focus();
        } else if (!evt.shiftKey && document.activeElement === last) {
          evt.preventDefault();
          first.focus();
        }
      }
    });
  }

  function initAdminClassForm() {
    document.querySelectorAll("form[data-admin-class-form]").forEach(function (form) {
      var artSelect = form.querySelector("[data-class-art-select]");
      var instructorSelect = form.querySelector("[data-class-instructor-select]");
      var instructorHint = form.querySelector("[data-class-instructor-hint]");
      var beltGroup = form.querySelector("[data-class-belt-group]");
      var beltSelects = Array.prototype.slice.call(form.querySelectorAll("[data-class-belt-select]"));
      var roomSelect = form.querySelector("[data-class-room-select]");
      if (!artSelect || !instructorSelect) {
        return;
      }

      var allInstructors = Array.prototype.slice.call(instructorSelect.options)
        .filter(function (opt) { return opt.value !== ""; })
        .map(function (opt) {
          var rawIds = opt.getAttribute("data-martial-art-ids") || "";
          var artIds = rawIds.split(",").map(function (s) { return s.trim(); }).filter(Boolean);
          return {
            value: opt.value,
            text: opt.textContent,
            artIds: artIds
          };
        });

      var beltCatalogs = beltSelects.map(function (sel) {
        var placeholder = sel.options[0] ? sel.options[0].textContent : "Không giới hạn";
        var options = Array.prototype.slice.call(sel.options)
          .filter(function (opt) { return opt.value !== ""; })
          .map(function (opt) {
            return {
              value: opt.value,
              text: opt.textContent,
              artId: (opt.getAttribute("data-martial-art-id") || "").trim()
            };
          });
        return { select: sel, placeholder: placeholder, options: options };
      });

      function syncByMartialArt() {
        var selectedArtId = artSelect.value ? artSelect.value.trim() : "";
        var selectedArtOpt = artSelect.options[artSelect.selectedIndex];
        var hasBelt = selectedArtOpt && selectedArtOpt.getAttribute("data-has-belt") === "true";

        // 1. Lọc danh sách HLV chỉ giữ HLV có chuyên môn dạy nhóm bộ môn đang chọn
        var prevInstructorVal = instructorSelect.value;
        instructorSelect.innerHTML = "";
        var defaultOpt = document.createElement("option");
        defaultOpt.value = "";

        if (!selectedArtId) {
          defaultOpt.textContent = "-- Vui lòng chọn bộ môn võ trước --";
          instructorSelect.appendChild(defaultOpt);
          instructorSelect.disabled = true;
          if (instructorHint) {
            instructorHint.textContent = "Chọn bộ môn võ trước để lọc đúng Huấn luyện viên có chuyên môn.";
          }
        } else {
          var eligible = allInstructors.filter(function (item) {
            return item.artIds.indexOf(selectedArtId) !== -1;
          });
          if (eligible.length === 0) {
            defaultOpt.textContent = "-- Chưa có HLV có chuyên môn dạy nhóm bộ môn này --";
            instructorSelect.appendChild(defaultOpt);
            instructorSelect.disabled = true;
            if (instructorHint) {
              instructorHint.textContent = "Bộ môn này hiện chưa có HLV nào được gán quyền đứng lớp nhóm.";
            }
          } else {
            defaultOpt.textContent = "-- Chọn Huấn luyện viên (" + eligible.length + " HLV phù hợp) --";
            instructorSelect.appendChild(defaultOpt);
            var matchedPrev = false;
            eligible.forEach(function (item) {
              var opt = document.createElement("option");
              opt.value = item.value;
              opt.textContent = item.text;
              if (item.value === prevInstructorVal) {
                opt.selected = true;
                matchedPrev = true;
              }
              instructorSelect.appendChild(opt);
            });
            if (!matchedPrev && eligible.length === 1) {
              instructorSelect.value = eligible[0].value;
            }
            instructorSelect.disabled = false;
            if (instructorHint) {
              instructorHint.textContent = "Chỉ hiển thị các HLV có chuyên môn dạy nhóm bộ môn đang chọn.";
            }
          }
        }

        // 2. Ẩn/hiện và lọc thang đai theo bộ môn
        if (beltGroup) {
          beltGroup.hidden = !selectedArtId || !hasBelt;
        }
        beltCatalogs.forEach(function (entry) {
          var prevVal = entry.select.value;
          entry.select.innerHTML = "";
          var emptyOpt = document.createElement("option");
          emptyOpt.value = "";
          emptyOpt.textContent = entry.placeholder;
          entry.select.appendChild(emptyOpt);

          if (selectedArtId && hasBelt) {
            entry.options
              .filter(function (o) { return o.artId === selectedArtId; })
              .forEach(function (o) {
                var opt = document.createElement("option");
                opt.value = o.value;
                opt.textContent = o.text;
                if (o.value === prevVal) {
                  opt.selected = true;
                }
                entry.select.appendChild(opt);
              });
            entry.select.disabled = false;
          } else {
            entry.select.value = "";
            entry.select.disabled = true;
          }
        });
      }

      function syncRoomReferenceHighlight() {
        if (!roomSelect) {
          return;
        }
        var selectedRoomId = roomSelect.value ? roomSelect.value.trim() : "";
        document.querySelectorAll("tr[data-ref-room-id]").forEach(function (row) {
          var rowRoomId = row.getAttribute("data-ref-room-id");
          row.style.opacity = !selectedRoomId || rowRoomId === selectedRoomId ? "1" : "0.45";
        });
      }

      artSelect.addEventListener("change", syncByMartialArt);
      if (roomSelect) {
        roomSelect.addEventListener("change", syncRoomReferenceHighlight);
      }

      syncByMartialArt();
      syncRoomReferenceHighlight();
    });
  }

  function buildPageSequence(current, total) {
    if (total <= 7) {
      var all = [];
      for (var i = 1; i <= total; i++) {
        all.push(i);
      }
      return all;
    }
    var pages = [1];
    var left = Math.max(2, current - 1);
    var right = Math.min(total - 1, current + 1);
    if (current <= 3) {
      left = 2;
      right = 4;
    } else if (current >= total - 2) {
      left = total - 3;
      right = total - 1;
    }
    if (left > 2) {
      pages.push("...");
    }
    for (var p = left; p <= right; p++) {
      pages.push(p);
    }
    if (right < total - 1) {
      pages.push("...");
    }
    pages.push(total);
    return pages;
  }

  function normalizeSearchText(str) {
    return String(str || "")
      .toLowerCase()
      .normalize("NFD")
      .replace(/[\u0300-\u036f]/g, "")
      .replace(/đ/g, "d")
      .replace(/\s+/g, " ")
      .trim();
  }

  function extractSearchableText(el) {
    if (!el) {
      return "";
    }
    var parts = [];
    if (typeof document.createTreeWalker === "function" && window.NodeFilter) {
      var walker = document.createTreeWalker(el, NodeFilter.SHOW_TEXT, null, false);
      var node = walker.nextNode();
      while (node) {
        var parent = node.parentElement;
        if (parent) {
          var tag = parent.tagName;
          if (tag !== "SCRIPT" && tag !== "STYLE" && (tag !== "OPTION" || parent.selected)) {
            var val = node.nodeValue;
            if (val && val.trim()) {
              parts.push(val);
            }
          }
        }
        node = walker.nextNode();
      }
    } else {
      parts.push(el.textContent || "");
    }
    return normalizeSearchText(parts.join(" "));
  }

  function initPagination(root) {
    var scope = root || document;
    var candidates = [];

    scope.querySelectorAll('[data-paginate]:not([data-paginate="false"])').forEach(function (el) {
      if (candidates.indexOf(el) === -1) {
        candidates.push(el);
      }
    });
    scope.querySelectorAll('table.table:not([data-paginate="false"])').forEach(function (el) {
      if (candidates.indexOf(el) === -1) {
        candidates.push(el);
      }
    });

    var prefersReduced = window.matchMedia && window.matchMedia("(prefers-reduced-motion: reduce)").matches;

    candidates.forEach(function (container) {
      var rawSize = parseInt(container.getAttribute("data-paginate"), 10);
      var pageSize = !isNaN(rawSize) && rawSize > 0 ? rawSize : 5;

      var isTable = container.tagName === "TABLE";
      var allItems = [];
      if (isTable) {
        var tbody = container.tBodies && container.tBodies.length ? container.tBodies[0] : null;
        if (!tbody) {
          return;
        }
        allItems = Array.prototype.slice.call(tbody.children).filter(function (child) {
          return child.tagName === "TR" && !child.hasAttribute("data-pagination-ignore");
        });
      } else {
        var itemSelector = container.getAttribute("data-paginate-item");
        allItems = Array.prototype.slice.call(container.children).filter(function (child) {
          if (child.hasAttribute("data-pagination-ignore") || child.classList.contains("pagination-bar")) {
            return false;
          }
          if (itemSelector) {
            return typeof child.matches === "function" && child.matches(itemSelector);
          }
          return true;
        });
      }

      var anchor = isTable && container.parentElement && container.parentElement.classList.contains("table-wrap")
        ? container.parentElement
        : container;

      if (anchor.previousElementSibling && anchor.previousElementSibling.getAttribute("data-list-search-generated") === "true") {
        anchor.previousElementSibling.remove();
      }
      while (anchor.nextElementSibling && (
        anchor.nextElementSibling.getAttribute("data-pagination-generated") === "true" ||
        anchor.nextElementSibling.getAttribute("data-list-empty-generated") === "true"
      )) {
        anchor.nextElementSibling.remove();
      }

      if (allItems.length === 0) {
        return;
      }

      var searchableIndex = allItems.map(function (item) {
        return extractSearchableText(item);
      });

      var card = anchor.closest(".card");
      var hasHeaderSearch = Boolean(card && card.querySelector('.card__header input[type="search"]'));
      var enableSearch = container.getAttribute("data-searchable") !== "false" && !hasHeaderSearch;

      var searchMetaEl = null;
      var emptyEl = null;
      var currentQuery = "";

      if (enableSearch) {
        var searchBar = document.createElement("div");
        searchBar.className = "list-search-bar";
        searchBar.setAttribute("data-list-search-generated", "true");

        var fieldWrap = document.createElement("div");
        fieldWrap.className = "list-search-field";
        fieldWrap.innerHTML =
          '<svg class="list-search-field__icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">' +
            '<circle cx="11" cy="11" r="8"></circle>' +
            '<line x1="21" y1="21" x2="16.65" y2="16.65"></line>' +
          '</svg>';

        var searchInput = document.createElement("input");
        searchInput.type = "search";
        searchInput.className = "form-control list-search-field__input";
        searchInput.placeholder = container.getAttribute("data-search-placeholder") || uiText("searchPlaceholder");
        searchInput.setAttribute("aria-label", uiText("searchAria"));
        searchInput.setAttribute("autocomplete", "off");

        var clearBtn = document.createElement("button");
        clearBtn.type = "button";
        clearBtn.className = "list-search-field__clear";
        clearBtn.setAttribute("aria-label", uiText("searchClearAria"));
        clearBtn.textContent = "×";
        clearBtn.hidden = true;

        fieldWrap.appendChild(searchInput);
        fieldWrap.appendChild(clearBtn);

        searchMetaEl = document.createElement("div");
        searchMetaEl.className = "list-search-meta";
        searchMetaEl.hidden = true;

        searchBar.appendChild(fieldWrap);
        searchBar.appendChild(searchMetaEl);
        anchor.insertAdjacentElement("beforebegin", searchBar);

        emptyEl = document.createElement("div");
        emptyEl.className = "list-search-empty";
        emptyEl.setAttribute("data-list-empty-generated", "true");
        emptyEl.textContent = uiText("searchEmpty");
        emptyEl.hidden = true;
        anchor.insertAdjacentElement("afterend", emptyEl);

        searchInput.addEventListener("keydown", function (evt) {
          if (evt.key === "Enter") {
            evt.preventDefault();
          }
        });

        searchInput.addEventListener("input", function () {
          currentQuery = normalizeSearchText(searchInput.value);
          clearBtn.hidden = currentQuery === "";
          applySearchAndRender(1, false);
        });

        clearBtn.addEventListener("click", function () {
          searchInput.value = "";
          currentQuery = "";
          clearBtn.hidden = true;
          applySearchAndRender(1, false);
          searchInput.focus();
        });
      }

      var nav = document.createElement("nav");
      nav.className = "pagination-bar";
      nav.setAttribute("data-pagination-generated", "true");
      nav.setAttribute("aria-label", uiText("paginationNavAria"));
      nav.hidden = true;

      var infoEl = document.createElement("div");
      infoEl.className = "pagination-bar__info";

      var controlsEl = document.createElement("div");
      controlsEl.className = "pagination-bar__controls";

      nav.appendChild(infoEl);
      nav.appendChild(controlsEl);
      (emptyEl || anchor).insertAdjacentElement("afterend", nav);

      var filteredItems = allItems.slice();
      var currentPage = 1;

      function applySearchAndRender(page, shouldScroll) {
        if (!currentQuery) {
          filteredItems = allItems.slice();
        } else {
          var terms = currentQuery.split(" ").filter(Boolean);
          filteredItems = [];
          for (var i = 0; i < allItems.length; i++) {
            var haystack = searchableIndex[i];
            var matched = true;
            for (var t = 0; t < terms.length; t++) {
              if (haystack.indexOf(terms[t]) === -1) {
                matched = false;
                break;
              }
            }
            if (matched) {
              filteredItems.push(allItems[i]);
            }
          }
        }

        if (searchMetaEl) {
          if (currentQuery) {
            searchMetaEl.textContent = uiText("searchMatchCount")
              .replace("{matched}", String(filteredItems.length))
              .replace("{total}", String(allItems.length));
            searchMetaEl.hidden = false;
          } else {
            searchMetaEl.hidden = true;
          }
        }

        renderPage(page, shouldScroll);
      }

      function renderPage(page, shouldScroll) {
        var totalItems = filteredItems.length;
        var totalPages = Math.max(1, Math.ceil(totalItems / pageSize));
        currentPage = Math.max(1, Math.min(totalPages, page));
        var startIdx = (currentPage - 1) * pageSize;
        var endIdx = Math.min(startIdx + pageSize, totalItems);

        allItems.forEach(function (item) {
          item.hidden = true;
          item.classList.add("is-page-hidden");
        });

        for (var idx = startIdx; idx < endIdx; idx++) {
          filteredItems[idx].hidden = false;
          filteredItems[idx].classList.remove("is-page-hidden");
        }

        if (emptyEl) {
          emptyEl.hidden = totalItems > 0;
        }
        anchor.hidden = totalItems === 0;
        anchor.classList.toggle("is-page-hidden", totalItems === 0);

        if (totalItems <= pageSize) {
          nav.hidden = true;
          nav.classList.add("is-page-hidden");
          return;
        }

        nav.hidden = false;
        nav.classList.remove("is-page-hidden");
        infoEl.textContent = uiText("paginationInfo")
          .replace("{start}", String(startIdx + 1))
          .replace("{end}", String(endIdx))
          .replace("{total}", String(totalItems));

        controlsEl.innerHTML = "";

        var prevBtn = document.createElement("button");
        prevBtn.type = "button";
        prevBtn.className = "pagination-btn";
        prevBtn.textContent = "‹ " + uiText("paginationPrev");
        prevBtn.setAttribute("aria-label", uiText("paginationPrevAria"));
        prevBtn.disabled = currentPage <= 1;
        prevBtn.addEventListener("click", function () {
          renderPage(currentPage - 1, true);
        });
        controlsEl.appendChild(prevBtn);

        buildPageSequence(currentPage, totalPages).forEach(function (token) {
          if (token === "...") {
            var dots = document.createElement("span");
            dots.className = "pagination-ellipsis";
            dots.setAttribute("aria-hidden", "true");
            dots.textContent = "…";
            controlsEl.appendChild(dots);
            return;
          }
          var pageBtn = document.createElement("button");
          pageBtn.type = "button";
          pageBtn.className = "pagination-btn" + (token === currentPage ? " is-active" : "");
          pageBtn.textContent = String(token);
          pageBtn.setAttribute("aria-label", uiText("paginationPageAria") + token);
          if (token === currentPage) {
            pageBtn.setAttribute("aria-current", "page");
          } else {
            pageBtn.addEventListener("click", function () {
              renderPage(token, true);
            });
          }
          controlsEl.appendChild(pageBtn);
        });

        var nextBtn = document.createElement("button");
        nextBtn.type = "button";
        nextBtn.className = "pagination-btn";
        nextBtn.textContent = uiText("paginationNext") + " ›";
        nextBtn.setAttribute("aria-label", uiText("paginationNextAria"));
        nextBtn.disabled = currentPage >= totalPages;
        nextBtn.addEventListener("click", function () {
          renderPage(currentPage + 1, true);
        });
        controlsEl.appendChild(nextBtn);

        if (shouldScroll) {
          var scrollTarget = anchor.closest(".card") || anchor;
          var rect = scrollTarget.getBoundingClientRect();
          if (rect.top < 80) {
            window.scrollTo({
              top: Math.max(0, window.scrollY + rect.top - 92),
              behavior: prefersReduced ? "auto" : "smooth"
            });
          }
        }
      }

      applySearchAndRender(1, false);
    });
  }

  function initScheduleCalendars(root) {
    var scope = root || document;
    scope.querySelectorAll("[data-schedule-calendar]").forEach(function (calRoot) {
      if (calRoot.getAttribute("data-calendar-initialized") === "true") {
        return;
      }
      calRoot.setAttribute("data-calendar-initialized", "true");

      var events = [];
      calRoot.querySelectorAll("[data-cal-event]").forEach(function (el) {
        var dateStr = (el.getAttribute("data-date") || "").trim();
        if (!dateStr) {
          return;
        }
        events.push({
          date: dateStr,
          start: (el.getAttribute("data-start") || "00:00").trim(),
          end: (el.getAttribute("data-end") || "").trim(),
          timeRange: (el.getAttribute("data-time-range") || "").trim(),
          title: (el.getAttribute("data-title") || "").trim(),
          subtitle: (el.getAttribute("data-subtitle") || "").trim(),
          room: (el.getAttribute("data-room") || "").trim(),
          meta: (el.getAttribute("data-meta") || "").trim(),
          statusLabel: (el.getAttribute("data-status-label") || (el.querySelector("[data-cal-status]") ? el.querySelector("[data-cal-status]").textContent : "")).trim(),
          variant: (el.getAttribute("data-variant") || "heritage").trim(),
          badge: (el.getAttribute("data-badge") || "").trim(),
          href: (el.getAttribute("data-href") || "").trim(),
          actionLabel: (el.getAttribute("data-action-label") || "").trim()
        });
      });

      events.sort(function (a, b) {
        if (a.date !== b.date) {
          return a.date < b.date ? -1 : 1;
        }
        return a.start < b.start ? -1 : (a.start > b.start ? 1 : 0);
      });

      var eventsByDate = {};
      events.forEach(function (ev) {
        if (!eventsByDate[ev.date]) {
          eventsByDate[ev.date] = [];
        }
        eventsByDate[ev.date].push(ev);
      });

      function parseIsoDate(str) {
        var parts = String(str || "").split("-");
        if (parts.length !== 3) {
          return null;
        }
        var d = new Date(Number(parts[0]), Number(parts[1]) - 1, Number(parts[2]));
        return isNaN(d.getTime()) ? null : d;
      }

      function toIsoDate(d) {
        var y = d.getFullYear();
        var m = String(d.getMonth() + 1).padStart(2, "0");
        var day = String(d.getDate()).padStart(2, "0");
        return y + "-" + m + "-" + day;
      }

      function formatDdMm(d) {
        return String(d.getDate()).padStart(2, "0") + "/" + String(d.getMonth() + 1).padStart(2, "0");
      }

      function formatDdMmYyyy(d) {
        return formatDdMm(d) + "/" + d.getFullYear();
      }

      function addDays(d, days) {
        return new Date(d.getFullYear(), d.getMonth(), d.getDate() + days);
      }

      function startOfIsoWeek(d) {
        var dow = d.getDay(); // 0=Sun, 1=Mon..6=Sat
        var diff = dow === 0 ? -6 : 1 - dow;
        return addDays(d, diff);
      }

      function getTimeBandKey(startStr) {
        var parts = String(startStr || "00:00").split(":");
        var mins = (parseInt(parts[0], 10) || 0) * 60 + (parseInt(parts[1], 10) || 0);
        if (mins < 12 * 60) {
          return "morning";
        }
        if (mins < 17 * 60) {
          return "afternoon";
        }
        if (mins < 19 * 60 + 30) {
          return "evening1";
        }
        if (mins < 21 * 60) {
          return "evening2";
        }
        return "late";
      }

      var today = new Date();
      today = new Date(today.getFullYear(), today.getMonth(), today.getDate());
      var todayIso = toIsoDate(today);

      var initialDate = parseIsoDate(calRoot.getAttribute("data-initial-date")) || today;
      var anchorDate = new Date(initialDate.getFullYear(), initialDate.getMonth(), initialDate.getDate());
      var viewMode = "week"; // "week" | "month"

      var mount = calRoot.querySelector("[data-cal-mount]");
      if (!mount) {
        return;
      }

      var toolbar = document.createElement("div");
      toolbar.className = "cal-toolbar";

      var navGroup = document.createElement("div");
      navGroup.className = "cal-toolbar__nav";

      var prevBtn = document.createElement("button");
      prevBtn.type = "button";
      prevBtn.className = "btn btn--secondary btn--sm";

      var todayBtn = document.createElement("button");
      todayBtn.type = "button";
      todayBtn.className = "btn btn--ghost btn--sm";
      todayBtn.textContent = uiText("calToday");

      var nextBtn = document.createElement("button");
      nextBtn.type = "button";
      nextBtn.className = "btn btn--secondary btn--sm";

      navGroup.appendChild(prevBtn);
      navGroup.appendChild(todayBtn);
      navGroup.appendChild(nextBtn);

      var titleEl = document.createElement("h3");
      titleEl.className = "cal-toolbar__title";

      var rightGroup = document.createElement("div");
      rightGroup.className = "cal-toolbar__right";

      var dateJump = document.createElement("input");
      dateJump.type = "date";
      dateJump.className = "form-control cal-date-jump tabular-nums";
      dateJump.setAttribute("aria-label", uiText("calJumpDateAria"));

      var switchWrap = document.createElement("div");
      switchWrap.className = "cal-view-switch";
      switchWrap.setAttribute("role", "group");

      var weekModeBtn = document.createElement("button");
      weekModeBtn.type = "button";
      weekModeBtn.className = "cal-view-switch__btn";
      weekModeBtn.textContent = uiText("calViewWeek");

      var monthModeBtn = document.createElement("button");
      monthModeBtn.type = "button";
      monthModeBtn.className = "cal-view-switch__btn";
      monthModeBtn.textContent = uiText("calViewMonth");

      switchWrap.appendChild(weekModeBtn);
      switchWrap.appendChild(monthModeBtn);

      rightGroup.appendChild(dateJump);
      rightGroup.appendChild(switchWrap);

      toolbar.appendChild(navGroup);
      toolbar.appendChild(titleEl);
      toolbar.appendChild(rightGroup);

      var summaryTarget = calRoot.querySelector("[data-cal-summary]");
      var shell = document.createElement("div");
      shell.className = "timetable-shell";

      var emptyNote = document.createElement("p");
      emptyNote.className = "cal-empty-note";
      emptyNote.textContent = uiText("calEmptyPeriod");
      emptyNote.hidden = true;

      mount.innerHTML = "";
      mount.appendChild(toolbar);
      mount.appendChild(shell);
      mount.appendChild(emptyNote);

      function buildWeekSlotEl(ev) {
        var el = document.createElement(ev.href ? "a" : "div");
        el.className = "timetable-slot timetable-slot--portal timetable-slot--" + ev.variant + (ev.href ? "" : " timetable-slot--static");
        if (ev.href) {
          el.href = ev.href;
        }

        var top = document.createElement("div");
        top.className = "timetable-slot__top";

        var timeSpan = document.createElement("span");
        timeSpan.className = "timetable-slot__time tabular-nums";
        timeSpan.textContent = ev.timeRange || (ev.start + (ev.end ? " - " + ev.end : ""));
        top.appendChild(timeSpan);

        if (ev.subtitle || ev.badge) {
          var tagSpan = document.createElement("span");
          tagSpan.className = "timetable-slot__art";
          tagSpan.textContent = ev.badge || ev.subtitle;
          top.appendChild(tagSpan);
        }
        el.appendChild(top);

        var nameEl = document.createElement("div");
        nameEl.className = "timetable-slot__name";
        nameEl.textContent = ev.title;
        nameEl.title = ev.title;
        el.appendChild(nameEl);

        var metaWrap = document.createElement("div");
        metaWrap.className = "timetable-slot__meta";
        if (ev.room) {
          var roomLine = document.createElement("span");
          roomLine.className = "timetable-slot__meta-line";
          roomLine.textContent = ev.room;
          roomLine.title = ev.room;
          metaWrap.appendChild(roomLine);
        }
        if (ev.meta) {
          var metaLine = document.createElement("span");
          metaLine.className = "timetable-slot__meta-line";
          metaLine.textContent = ev.meta;
          metaLine.title = ev.meta;
          metaWrap.appendChild(metaLine);
        }
        el.appendChild(metaWrap);

        var foot = document.createElement("div");
        foot.className = "timetable-slot__foot";
        if (ev.statusLabel) {
          var stSpan = document.createElement("span");
          stSpan.className = "timetable-slot__level";
          stSpan.textContent = ev.statusLabel;
          foot.appendChild(stSpan);
        }
        if (ev.actionLabel) {
          var actSpan = document.createElement("span");
          actSpan.className = "timetable-slot__action";
          actSpan.textContent = ev.actionLabel + " →";
          foot.appendChild(actSpan);
        }
        el.appendChild(foot);

        return el;
      }

      function renderWeekView() {
        var weekStart = startOfIsoWeek(anchorDate);
        var weekEnd = addDays(weekStart, 6);
        var days = [];
        for (var i = 0; i < 7; i++) {
          var d = addDays(weekStart, i);
          days.push({
            date: d,
            iso: toIsoDate(d),
            ddMm: formatDdMm(d),
            weekend: i >= 5,
            isToday: toIsoDate(d) === todayIso
          });
        }

        prevBtn.textContent = "‹ " + uiText("calPrevWeek");
        nextBtn.textContent = uiText("calNextWeek") + " ›";
        titleEl.textContent = uiText("calWeekLabel") + " " + formatDdMmYyyy(weekStart) + " – " + formatDdMmYyyy(weekEnd);
        dateJump.value = toIsoDate(anchorDate);

        var daysFull = uiText("calDaysFull");
        var bands = uiText("calBands");
        var periodCount = 0;

        var scrollDiv = document.createElement("div");
        scrollDiv.className = "timetable-scroll";
        scrollDiv.tabIndex = 0;

        var table = document.createElement("table");
        table.className = "timetable timetable--portal";

        var thead = document.createElement("thead");
        var headRow = document.createElement("tr");

        var cornerTh = document.createElement("th");
        cornerTh.scope = "col";
        cornerTh.className = "timetable__corner";
        cornerTh.textContent = uiText("calTimeCol");
        headRow.appendChild(cornerTh);

        days.forEach(function (day, idx) {
          var th = document.createElement("th");
          th.scope = "col";
          th.className = "timetable__day-head"
            + (day.weekend ? " timetable__day-head--weekend" : "")
            + (day.isToday ? " timetable__day-head--today" : "");

          var nameSpan = document.createElement("span");
          nameSpan.className = "timetable__day-name";
          nameSpan.textContent = daysFull[idx];

          var dateSpan = document.createElement("span");
          dateSpan.className = "timetable__day-date";
          dateSpan.textContent = day.ddMm;

          th.appendChild(nameSpan);
          th.appendChild(dateSpan);
          headRow.appendChild(th);
        });
        thead.appendChild(headRow);
        table.appendChild(thead);

        var tbody = document.createElement("tbody");
        bands.forEach(function (band) {
          var tr = document.createElement("tr");

          var timeTh = document.createElement("th");
          timeTh.scope = "row";
          timeTh.className = "timetable__time-col";

          var periodSpan = document.createElement("span");
          periodSpan.className = "timetable__period";
          periodSpan.textContent = band.label;

          var hintSpan = document.createElement("span");
          hintSpan.className = "timetable__time-hint tabular-nums";
          hintSpan.textContent = band.hint;

          timeTh.appendChild(periodSpan);
          timeTh.appendChild(hintSpan);
          tr.appendChild(timeTh);

          days.forEach(function (day) {
            var td = document.createElement("td");
            td.className = "timetable__cell"
              + (day.weekend ? " timetable__cell--weekend" : "")
              + (day.isToday ? " timetable__cell--today" : "");

            var stack = document.createElement("div");
            stack.className = "timetable__cell-stack";

            var dayEvents = (eventsByDate[day.iso] || []).filter(function (ev) {
              return getTimeBandKey(ev.start) === band.key;
            });

            if (dayEvents.length === 0) {
              var emptySpan = document.createElement("span");
              emptySpan.className = "timetable__empty-cell";
              emptySpan.textContent = "—";
              stack.appendChild(emptySpan);
            } else {
              dayEvents.forEach(function (ev) {
                periodCount++;
                stack.appendChild(buildWeekSlotEl(ev));
              });
            }

            td.appendChild(stack);
            tr.appendChild(td);
          });

          tbody.appendChild(tr);
        });

        table.appendChild(tbody);
        scrollDiv.appendChild(table);
        shell.innerHTML = "";
        shell.appendChild(scrollDiv);

        if (summaryTarget) {
          summaryTarget.textContent = uiText("calSessionsInWeek").replace("{count}", String(periodCount));
        }
        emptyNote.hidden = periodCount > 0;
      }

      function renderMonthView() {
        var year = anchorDate.getFullYear();
        var month = anchorDate.getMonth();
        var firstOfMonth = new Date(year, month, 1);
        var lastOfMonth = new Date(year, month + 1, 0);
        var gridStart = startOfIsoWeek(firstOfMonth);

        var lastDow = lastOfMonth.getDay(); // 0=Sun..6=Sat
        var endOffset = lastDow === 0 ? 0 : 7 - lastDow;
        var gridEnd = addDays(lastOfMonth, endOffset);

        prevBtn.textContent = "‹ " + uiText("calPrevMonth");
        nextBtn.textContent = uiText("calNextMonth") + " ›";
        titleEl.textContent = uiText("calMonthLabel") + " " + String(month + 1).padStart(2, "0") + " / " + year;
        dateJump.value = toIsoDate(anchorDate);

        var daysFull = uiText("calDaysFull");
        var scrollDiv = document.createElement("div");
        scrollDiv.className = "cal-month-scroll";

        var grid = document.createElement("div");
        grid.className = "cal-month-grid";

        daysFull.forEach(function (label, idx) {
          var head = document.createElement("div");
          head.className = "cal-month-head" + (idx >= 5 ? " cal-month-head--weekend" : "");
          head.textContent = label;
          grid.appendChild(head);
        });

        var periodCount = 0;
        var cursor = new Date(gridStart.getFullYear(), gridStart.getMonth(), gridStart.getDate());
        while (cursor <= gridEnd) {
          (function (cellDate) {
            var iso = toIsoDate(cellDate);
            var isOutside = cellDate.getMonth() !== month;
            var isToday = iso === todayIso;
            var dow = cellDate.getDay();
            var isWeekend = dow === 0 || dow === 6;

            var cell = document.createElement("div");
            cell.className = "cal-month-cell"
              + (isWeekend ? " cal-month-cell--weekend" : "")
              + (isOutside ? " cal-month-cell--outside" : "")
              + (isToday ? " cal-month-cell--today" : "");

            var cellHead = document.createElement("div");
            cellHead.className = "cal-month-cell__head";

            var dayBtn = document.createElement("button");
            dayBtn.type = "button";
            dayBtn.className = "cal-month-day-btn";
            dayBtn.textContent = (cellDate.getDate() === 1 || isOutside)
              ? formatDdMm(cellDate)
              : String(cellDate.getDate()).padStart(2, "0");
            dayBtn.title = uiText("calSwitchToWeekTitle");
            dayBtn.addEventListener("click", function () {
              anchorDate = new Date(cellDate.getFullYear(), cellDate.getMonth(), cellDate.getDate());
              viewMode = "week";
              render();
            });
            cellHead.appendChild(dayBtn);
            cell.appendChild(cellHead);

            var dayEvents = eventsByDate[iso] || [];
            if (dayEvents.length > 0) {
              var evList = document.createElement("div");
              evList.className = "cal-month-events";
              dayEvents.forEach(function (ev) {
                if (!isOutside) {
                  periodCount++;
                }
                var evEl = document.createElement(ev.href ? "a" : "div");
                evEl.className = "cal-month-event cal-month-event--" + ev.variant;
                if (ev.href) {
                  evEl.href = ev.href;
                }
                evEl.title = (ev.timeRange ? ev.timeRange + " · " : "") + ev.title + (ev.room ? " · " + ev.room : "");

                var tSpan = document.createElement("span");
                tSpan.className = "cal-month-event__time";
                tSpan.textContent = ev.timeRange || ev.start;
                evEl.appendChild(tSpan);

                var nameSpan = document.createElement("span");
                nameSpan.className = "cal-month-event__title";
                nameSpan.textContent = ev.title;
                evEl.appendChild(nameSpan);

                if (ev.room || ev.statusLabel) {
                  var mSpan = document.createElement("span");
                  mSpan.className = "cal-month-event__meta";
                  mSpan.textContent = [ev.room, ev.statusLabel].filter(Boolean).join(" · ");
                  evEl.appendChild(mSpan);
                }

                evList.appendChild(evEl);
              });
              cell.appendChild(evList);
            }

            grid.appendChild(cell);
          })(new Date(cursor.getFullYear(), cursor.getMonth(), cursor.getDate()));

          cursor = addDays(cursor, 1);
        }

        scrollDiv.appendChild(grid);
        shell.innerHTML = "";
        shell.appendChild(scrollDiv);

        if (summaryTarget) {
          summaryTarget.textContent = uiText("calSessionsInMonth").replace("{count}", String(periodCount));
        }
        emptyNote.hidden = periodCount > 0;
      }

      function render() {
        weekModeBtn.classList.toggle("is-active", viewMode === "week");
        weekModeBtn.setAttribute("aria-pressed", String(viewMode === "week"));
        monthModeBtn.classList.toggle("is-active", viewMode === "month");
        monthModeBtn.setAttribute("aria-pressed", String(viewMode === "month"));

        if (viewMode === "month") {
          renderMonthView();
        } else {
          renderWeekView();
        }
      }

      prevBtn.addEventListener("click", function () {
        if (viewMode === "month") {
          anchorDate = new Date(anchorDate.getFullYear(), anchorDate.getMonth() - 1, 1);
        } else {
          anchorDate = addDays(anchorDate, -7);
        }
        render();
      });

      nextBtn.addEventListener("click", function () {
        if (viewMode === "month") {
          anchorDate = new Date(anchorDate.getFullYear(), anchorDate.getMonth() + 1, 1);
        } else {
          anchorDate = addDays(anchorDate, 7);
        }
        render();
      });

      todayBtn.addEventListener("click", function () {
        anchorDate = new Date(today.getFullYear(), today.getMonth(), today.getDate());
        render();
      });

      dateJump.addEventListener("change", function () {
        var parsed = parseIsoDate(dateJump.value);
        if (parsed) {
          anchorDate = parsed;
          render();
        }
      });

      weekModeBtn.addEventListener("click", function () {
        viewMode = "week";
        render();
      });

      monthModeBtn.addEventListener("click", function () {
        viewMode = "month";
        render();
      });

      render();
    });
  }

  function initBeltRankDragReorder(root) {
    var scope = root || document;
    scope.querySelectorAll("table[data-belt-reorder-table]").forEach(function (table) {
      if (table.getAttribute("data-reorder-bound") === "true") {
        return;
      }
      table.setAttribute("data-reorder-bound", "true");

      var tbody = table.tBodies && table.tBodies.length ? table.tBodies[0] : null;
      if (!tbody) {
        return;
      }

      var cardBody = table.closest(".card__body") || scope;
      var reorderForm = cardBody.querySelector("form[data-belt-reorder-form]");
      var statusEl = cardBody.querySelector("[data-belt-reorder-status]");
      var reorderUrl = reorderForm ? reorderForm.getAttribute("action") : "/admin/belt-ranks/reorder";
      var csrfInput = reorderForm ? reorderForm.querySelector('input[name="_csrf"]') : null;

      var draggedRow = null;
      var draggedArtId = null;
      var dropTarget = null;
      var dropAfter = false;
      var statusTimer = null;

      function setStatus(text, isError) {
        if (!statusEl) {
          return;
        }
        if (statusTimer) {
          window.clearTimeout(statusTimer);
          statusTimer = null;
        }
        statusEl.textContent = text || "";
        statusEl.classList.toggle("belt-reorder-status--error", Boolean(isError));
        if (text && !isError) {
          statusTimer = window.setTimeout(function () {
            statusEl.textContent = "";
          }, 3000);
        }
      }

      function clearIndicators() {
        tbody.querySelectorAll("tr.belt-rank-row").forEach(function (row) {
          row.classList.remove("is-drop-before", "is-drop-after", "is-drag-disabled");
        });
        dropTarget = null;
      }

      function getRowsForArt(artId) {
        return Array.prototype.slice.call(tbody.querySelectorAll('tr.belt-rank-row[data-martial-art-id="' + artId + '"]'));
      }

      function syncLevelLabels(artId) {
        var rows = getRowsForArt(artId);
        rows.forEach(function (row, idx) {
          var levelCell = row.querySelector("[data-level-cell]");
          if (levelCell) {
            levelCell.textContent = "Cấp " + (idx + 1);
          }
        });
        return rows;
      }

      function persistOrder(artId) {
        var rows = syncLevelLabels(artId);
        var params = new URLSearchParams();
        params.append("martialArtId", artId);
        rows.forEach(function (row) {
          var id = row.getAttribute("data-rank-id");
          if (id) {
            params.append("orderedIds", id);
          }
        });
        if (csrfInput && csrfInput.value) {
          params.append(csrfInput.name || "_csrf", csrfInput.value);
        }

        setStatus("Đang lưu thứ tự...", false);

        fetch(reorderUrl, {
          method: "POST",
          headers: {
            "Content-Type": "application/x-www-form-urlencoded; charset=UTF-8",
            "X-Requested-With": "XMLHttpRequest"
          },
          body: params.toString()
        })
          .then(function (resp) {
            if (!resp.ok) {
              throw new Error("HTTP " + resp.status);
            }
            return resp.json();
          })
          .then(function () {
            setStatus("Đã cập nhật thứ tự cấp đai.", false);
            rows.forEach(function (r) {
              r.classList.add("is-reordered-flash");
              window.setTimeout(function () {
                r.classList.remove("is-reordered-flash");
              }, 700);
            });
          })
          .catch(function () {
            setStatus("Không thể lưu thứ tự cấp đai. Vui lòng tải lại trang.", true);
          });
      }

      tbody.addEventListener("dragstart", function (evt) {
        var row = evt.target && evt.target.closest ? evt.target.closest("tr.belt-rank-row") : null;
        if (!row) {
          return;
        }
        draggedRow = row;
        draggedArtId = row.getAttribute("data-martial-art-id");
        row.classList.add("is-dragging");
        if (evt.dataTransfer) {
          evt.dataTransfer.effectAllowed = "move";
          evt.dataTransfer.setData("text/plain", row.getAttribute("data-rank-id") || "");
        }
        tbody.querySelectorAll("tr.belt-rank-row").forEach(function (other) {
          if (other.getAttribute("data-martial-art-id") !== draggedArtId) {
            other.classList.add("is-drag-disabled");
          }
        });
      });

      tbody.addEventListener("dragover", function (evt) {
        if (!draggedRow) {
          return;
        }
        var target = evt.target && evt.target.closest ? evt.target.closest("tr.belt-rank-row") : null;
        if (!target || target === draggedRow) {
          return;
        }
        if (target.getAttribute("data-martial-art-id") !== draggedArtId) {
          return;
        }
        evt.preventDefault();
        if (evt.dataTransfer) {
          evt.dataTransfer.dropEffect = "move";
        }
        var rect = target.getBoundingClientRect();
        var after = evt.clientY > rect.top + rect.height / 2;

        tbody.querySelectorAll("tr.belt-rank-row").forEach(function (row) {
          row.classList.remove("is-drop-before", "is-drop-after");
        });
        target.classList.add(after ? "is-drop-after" : "is-drop-before");
        dropTarget = target;
        dropAfter = after;
      });

      tbody.addEventListener("drop", function (evt) {
        if (!draggedRow || !dropTarget || dropTarget === draggedRow) {
          return;
        }
        if (dropTarget.getAttribute("data-martial-art-id") !== draggedArtId) {
          return;
        }
        evt.preventDefault();
        var artIdToSave = draggedArtId;
        if (dropAfter) {
          dropTarget.insertAdjacentElement("afterend", draggedRow);
        } else {
          dropTarget.insertAdjacentElement("beforebegin", draggedRow);
        }
        clearIndicators();
        persistOrder(artIdToSave);
      });

      tbody.addEventListener("dragend", function () {
        if (draggedRow) {
          draggedRow.classList.remove("is-dragging");
        }
        draggedRow = null;
        draggedArtId = null;
        clearIndicators();
      });
    });
  }
})();
