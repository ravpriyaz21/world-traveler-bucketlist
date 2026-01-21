import React, { useState, useEffect } from "react";
import { PinStatus } from "./WorldMap";

export type Priority = "HIGH" | "MEDIUM" | "LOW";

export interface PinFormValues {
  countryCode: string;
  status: PinStatus;
  priority: Priority;
  notes: string;
}

interface PinModalProps {
  open: boolean;
  isEdit: boolean;
  initial: PinFormValues;
  onClose: () => void;
  onSave: (values: PinFormValues) => void;
}

const PinModal: React.FC<PinModalProps> = ({
  open,
  isEdit,
  initial,
  onClose,
  onSave
}) => {
  const [values, setValues] = useState<PinFormValues>(initial);

  useEffect(() => {
    setValues(initial);
  }, [initial]);

  if (!open) return null;

  const handleChange =
    (field: keyof PinFormValues) =>
    (e: React.ChangeEvent<HTMLSelectElement | HTMLInputElement | HTMLTextAreaElement>) => {
      setValues({ ...values, [field]: e.target.value });
    };

  const submit = (e: React.FormEvent) => {
    e.preventDefault();
    onSave(values);
  };

  return (
    <div className="modal-backdrop">
      <div className="modal">
        <h2>{isEdit ? "Edit Pin" : "Add Pin"}</h2>
        <form onSubmit={submit} className="modal-form">
          <div>
            <label>Country Code</label>
            <input
              value={values.countryCode}
              onChange={handleChange("countryCode")}
              maxLength={2}
              disabled={isEdit}
            />
          </div>
          <div>
            <label>Status</label>
            <select value={values.status} onChange={handleChange("status")}>
              <option value="WANT">Want</option>
              <option value="VISITED">Visited</option>
            </select>
          </div>
          <div>
            <label>Priority</label>
            <select value={values.priority} onChange={handleChange("priority")}>
              <option value="HIGH">High</option>
              <option value="MEDIUM">Medium</option>
              <option value="LOW">Low</option>
            </select>
          </div>
          <div>
            <label>Notes</label>
            <textarea
              value={values.notes}
              onChange={handleChange("notes")}
              maxLength={500}
            />
          </div>
          <div className="modal-actions">
            <button type="button" onClick={onClose}>
              Cancel
            </button>
            <button className="primary" type="submit">
              Save
            </button>
          </div>
        </form>
      </div>
    </div>
  );
};

export default PinModal;