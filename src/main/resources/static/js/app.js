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
      lightboxAlt: "Hình ảnh phóng lớn"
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
      lightboxAlt: "Enlarged image"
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
            initHorizontalCarousels(target);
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
})();
