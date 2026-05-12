import { UsersTable } from '@/components/admin/UsersTable';

export default function AdminUsersPage() {
  return (
    <div className="space-y-6">
      <h2 className="font-serif text-xl font-semibold">User Management</h2>
      <UsersTable />
    </div>
  );
}
