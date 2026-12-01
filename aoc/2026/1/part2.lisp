(defvar *lines* '())

(defmacro with-open-file ((sref_var file) &rest forms)
    `(let ((,sref_var (open ,file)))
            ,@forms
            (close ,sref_var)))

(with-open-file (infile "/Users/ben/git/lisp/aoc/2026/1/input.txt")
  (do ((line nil line) (done nil done))
    ((eq done t) *lines*)
    (setq line (read-line infile nil))
    (if (eq line nil) (setq done t) (push line *lines*))))

(defvar *reversedLines* '())
(dolist *lines* #'(lambda (x) (setq *reversedLines* (cons x *reversedLines*))))

(defvar *numbers* (mapcar #'parse-integer *reversedLines*))

; a-list for number to count of occurrences
(defvar *numberToCount* '())
(defvar loopCount 0)

(dolist *numbers* #'(lambda (num)
  (let ((entry (assoc num *numberToCount*)))
    (cond
      ((eq nil entry)
        (let ((newEntry (cons num 1)))
          (push newEntry *numberToCount*)))
      (t
        (let ((currCount (cdr entry)))
          (rplacd entry (+ currCount 1))
          (format t "after updating entry ~S" entry)))))))

;; have to declare as global as lambda captures don't get updated yet!
(defvar *lowestEntry* nil)
(defvar *lowestEntries* '())

(defun lowestCountEntry ()
  (dolist *numberToCount* #'(lambda (entry)
    (cond
      ((eq entry (assoc (car entry) *lowestEntries*))
        (format t "Skipping entry ~S as it was already the lowest before" entry))
      ((eq *lowestEntry* nil)
        (format t "first time, entry: ~S" entry) (setq *lowestEntry* entry))
      ((< (cdr entry) (cdr *lowestEntry*))
        (format t "updating lowest entry to: ~S" entry) (setq *lowestEntry* entry))
      (t)))))

; Yes this approach is bad ... we need to add sorting and removal functions, but for now this works.

(lowestCountEntry)
*lowestEntry*
(push *lowestEntry* *lowestEntries*)
*lowestEntries*

(setq *lowestEntry* nil)

(lowestCountEntry)
*lowestEntry*
(push *lowestEntry* *lowestEntries*)
*lowestEntries*

(setq *lowestEntry* nil)

(lowestCountEntry)
*lowestEntry*
(push *lowestEntry* *lowestEntries*)
*lowestEntries*

; Numbers with lowest entries, with counts:
; (we also still need to implement multiply function)
